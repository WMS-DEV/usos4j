set -euo pipefail

if [ "$#" -lt 4 ] || [ "$#" -gt 6 ]; then
  echo 'usage: check-api-compatibility.sh japicmp.jar baseline.jar candidate.jar report-directory [baseline-classpath] [candidate-classpath]' >&2
  exit 2
fi

tool=$1
baseline=$2
candidate=$3
report_directory=$4
mkdir -p "$report_directory"

baseline_entries=$(jar tf "$baseline")
internal_constructor_classes=(
  pl.wmsdev.usos4j.client.UsosUserAPI
  pl.wmsdev.usos4j.client.UsosServerAPI
)
while IFS= read -r entry; do
  internal_constructor_classes+=("$(sed -e 's/\.class$//' -e 's#/#.#g' <<< "$entry")")
done < <(grep -E '^pl/wmsdev/usos4j/model/.*\.class$' <<< "$baseline_entries")
released_internal_constructors=()
constructor_signatures() {
  xargs -n 200 javap -protected -classpath "$1" 2>/dev/null <<< "$classes" | sed -e 's/^[[:space:]]*//' -e 's/<[^<>]*>//g' -e 's/<[^<>]*>//g' | grep -E '^(public|protected) [^ ($]+\(' || true
}
classes=$(printf '%s\n' "${internal_constructor_classes[@]}")
candidate_signatures=$(constructor_signatures "$candidate")
while IFS= read -r signature; do
  [ -z "$signature" ] && continue
  if grep -Fxq "$signature" <<< "$candidate_signatures"; then
    continue
  fi
  declaration=${signature#* }
  class=${declaration%%\(*}
  parameters=${declaration#*\(}
  parameters=${parameters%%)*}
  parameters=${parameters// /}
  released_internal_constructors+=("$class#${class##*.}($parameters)")
done <<< "$(constructor_signatures "$baseline")"
while read -r change _; do
  released_internal_constructors+=("$change")
done < "$(dirname "$0")/accepted-api-changes.txt"
exclusions=$(IFS=';'; echo "${released_internal_constructors[*]}")

arguments=(
  --old "$baseline"
  --new "$candidate"
  -a protected
  --include pl.wmsdev.usos4j
  --only-modified
  --error-on-binary-incompatibility
  --error-on-source-incompatibility
  --reproducible-report
  --html-file "$report_directory/report.html"
  --xml-file "$report_directory/report.xml"
)
if [ -n "$exclusions" ]; then
  arguments+=(--exclude "$exclusions")
fi
if [ -n "${5:-}" ]; then
  arguments+=(--old-classpath "$5")
fi
if [ -n "${6:-}" ]; then
  arguments+=(--new-classpath "$6")
fi

if java -jar "$tool" "${arguments[@]}" > "$report_directory/report.txt" 2>&1; then
  cat "$report_directory/report.txt"
else
  result=$?
  cat "$report_directory/report.txt"
  exit "$result"
fi

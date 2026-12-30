package pl.wmsdev.usos4j.api.guide;

import pl.wmsdev.usos4j.model.guide.*;
import java.util.List;
import java.util.Map;

public interface UsosGuideServerAPI {

    List<UsosGuideChapter> guide(UsosGuideGuideParams params);

    UsosGuideChapter chapter(UsosGuideChapterParams params);

    Map<String, UsosGuideChapter> chapters(UsosGuideChaptersParams params);

    UsosGuideEntry entry(UsosGuideEntryParams params);

    Map<String, UsosGuideEntry> entries(UsosGuideEntriesParams params);

    UsosGuidePage page(UsosGuidePageParams params);

    Map<String, UsosGuidePage> pages(UsosGuidePagesParams params);
}

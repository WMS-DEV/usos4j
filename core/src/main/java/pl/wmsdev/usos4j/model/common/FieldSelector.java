package pl.wmsdev.usos4j.model.common;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.wmsdev.usos4j.docs.ExcludeField;
import pl.wmsdev.usos4j.utils.ArrayUtils;
import pl.wmsdev.usos4j.utils.StringUtils;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class FieldSelector {

    private String selectedFields;

    private static String extractFields(Class<? extends UsosObject> clazz) {
        Set<String> subfieldSelector = Arrays.stream(clazz.getDeclaredFields())
                .filter(field -> !field.isAnnotationPresent(ExcludeField.class))
                .map(field -> {
                    String parameter = StringUtils.camelToSnakeCase(field.getName());
                    JsonAlias jsonAlias = field.getAnnotation(JsonAlias.class);
                    if (jsonAlias != null && jsonAlias.value().length > 0)
                        parameter = jsonAlias.value()[0];
                    Class<?> fieldType = field.getType();
                    if (Collection.class.isAssignableFrom(field.getType())) {
                        ParameterizedType listType = (ParameterizedType) field.getGenericType();
                        fieldType = (Class<?>) listType.getActualTypeArguments()[0];
                    }
                    if (UsosCommonObject.class.isAssignableFrom(fieldType))
                        parameter += "[" + extractFields((Class<UsosObject>) fieldType) + "]";
                    return parameter;
                })
                .collect(Collectors.toSet());

        return String.join("|", subfieldSelector);
    }

    public static FieldSelector fromRequest(Class<? extends UsosObject> usosObjectClass) {
        return new FieldSelector(extractFields(usosObjectClass));
    }

    public static FieldSelector from(String... selectors) {
        if (selectors.length == 0) {
            throw new IllegalArgumentException("args cannot be empty");
        }
        return new FieldSelector(ArrayUtils.joinArray("|", selectors));
    }

    public FieldSelector addFields(String... fields) {
        if (fields.length == 0) {
            return this;
        }
        selectedFields += (selectedFields.equals("") ? "" : "|") + String.join("|", fields);
        return this;
    }

    public FieldSelector removeFields(String... fields) {
        Set<String> fieldsToRemove = new HashSet<>(Arrays.asList(fields));
        selectedFields = splitTopLevel(selectedFields).stream()
                .filter(selector -> !fieldsToRemove.contains(selector.split("\\[", 2)[0]))
                .collect(Collectors.joining("|"));
        return this;
    }

    private static List<String> splitTopLevel(String selector) {
        List<String> selectors = new ArrayList<>();
        int depth = 0;
        StringBuilder current = new StringBuilder();
        for (char character : selector.toCharArray()) {
            if (character == '[') {
                depth++;
            } else if (character == ']') {
                depth--;
            }
            if (character == '|' && depth == 0) {
                selectors.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }
        if (!current.isEmpty()) {
            selectors.add(current.toString());
        }
        return selectors;
    }
}

package com.company.jsonlib.instrospectors;

import com.company.jsonlib.annotations.FieldName;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

/**
 * Deserializer using StringTokenizer for efficient JSON parsing.
 * Completely token-based approach without character position tracking.
 */
public class DesrialisationIntrospector extends Introspector {

    private StringTokenizer tokenizer;
    private String lastToken;

    public DesrialisationIntrospector(Class<?> dtoType) {
        super(dtoType);
        this.dtoType = dtoType;
    }

    /**
     * Deserialize JSON string to DTO using StringTokenizer
     */
    public <T> T toDTO(StringTokenizer externalTokenizer, Class<T> dtoType) {
        this.tokenizer = externalTokenizer;
        this.lastToken = null;

        T dtoInstance;
        try {
            dtoInstance = dtoType.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate " + dtoType.getName(), e);
        }

        // Parse the root object
        Map<String, Object> parsedData = parseObject();

        // Populate DTO fields from parsed data
        for (Map.Entry<String, Object> entry : parsedData.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            Field field = findField(dtoType, key);
            if (field == null) {
                continue; // Skip unknown fields
            }

            try {
                field.setAccessible(true);
                Object castedValue = castValue(value, field.getType(), field);
                field.set(dtoInstance, castedValue);
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Cannot set field: " + field.getName(), e);
            }
        }

        return dtoInstance;
    }

    /**
     * Parse a JSON object: {...}
     */
    private Map<String, Object> parseObject() {
        String token = nextToken();
        if (!token.equals("{")) {
            throw new IllegalArgumentException("Expected '{' but got '" + token + "'");
        }

        Map<String, Object> map = new LinkedHashMap<>();

        while (hasMoreTokens()) {
            token = nextToken();

            // Check for closing brace
            if (token.equals("}")) {
                break;
            }

            // Skip commas
            if (token.equals(",")) {
                token = nextToken();
            }

            // Parse key (string in quotes)
            String key = parseStringToken(token);
            // Expect colon separator
            token = nextToken();
            if (!token.equals(":")) {
                throw new IllegalArgumentException("Expected ':' but got '" + token + "'");
            }

            // Parse value (any JSON value)
            Object value = parseValue();
            map.put(key, value);
        }

        return map;
    }

    /**
     * Parse any JSON value: object, array, string, number, boolean, null
     */
    private Object parseValue() {
        String token = nextToken();

        if (token.equals("{")) {
            return parseObjectContent();
        } else if (token.equals("[")) {
            return parseArray();
        } else if (token.startsWith("\"")) {
            return parseStringToken(token);
        } else if (token.equals("true")) {
            return true;
        } else if (token.equals("false")) {
            return false;
        } else if (token.equals("null")) {
            return null;
        } else {
            return parseNumber(token);
        }
    }

    /**
     * Parse nested object content (called after '{' is consumed)
     */
    private Map<String, Object> parseObjectContent() {
        Map<String, Object> nested = new LinkedHashMap<>();

        while (hasMoreTokens()) {
            String token = nextToken();

            if (token.equals("}")) {
                break;
            }

            if (token.equals(",")) {
                token = nextToken();
            }

            String key = parseStringToken(token);
            token = nextToken();

            if (!token.equals(":")) {
                throw new IllegalArgumentException("Expected ':' but got '" + token + "'");
            }

            Object value = parseValue();
            nested.put(key, value);
        }

        return nested;
    }

    /**
     * Parse a JSON array: [...]
     */
    private List<Object> parseArray() {
        List<Object> list = new ArrayList<>();

        while (hasMoreTokens()) {
            String token = peekToken();

            if (token.equals("]")) {
                nextToken(); // consume ']'
                break;
            }

            if (token.equals(",")) {
                nextToken(); // skip comma
                continue;
            }

            Object value = parseValue();
            list.add(value);
        }

        return list;
    }

    /**
     * Parse a string value, handling quotes and underscores
     */
private String parseStringToken(String token) {
    // The token must be starting quote
    if (!token.equals("\"")) {
        throw new IllegalArgumentException("Expected opening quote but got '" + token + "'");
    }

    StringBuilder sb = new StringBuilder();

    // accumulate tokens until closing quote
    while (true) {
        String next = nextToken();
        if (next.equals("\"")) {
            break; // end of string
        }
        sb.append(next);
    }

    return sb.toString().replace("_", " ");
}

    /**
     * Parse a numeric value
     */
    private Number parseNumber(String token) {
        try {
            if (token.contains(".")) {
                return Double.parseDouble(token);
            } else if (token.contains("e") || token.contains("E")) {
                return Double.parseDouble(token);
            } else {
                long value = Long.parseLong(token);
                // Return as int if it fits
                if (value <= Integer.MAX_VALUE && value >= Integer.MIN_VALUE) {
                    return (int) value;
                }
                return value;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number: '" + token + "'", e);
        }
    }

    /**
     * Get next token, skipping whitespace
     */
    private String nextToken() {
        if (lastToken != null) {
            String tmp = lastToken;
            lastToken = null;
            return tmp;
        }

        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken();
            // Skip whitespace tokens
            if (!token.trim().isEmpty()) {
                return token.trim();
            }
        }

        throw new IllegalArgumentException("Unexpected end of JSON input");
    }

    /**
     * Peek at next token without consuming it
     */
    private String peekToken() {
        if (lastToken != null) {
            return lastToken;
        }

        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken();
            if (!token.trim().isEmpty()) {
                lastToken = token.trim();
                return lastToken;
            }
        }

        return null;
    }

    /**
     * Check if more tokens available
     */
    private boolean hasMoreTokens() {
        return lastToken != null || tokenizer.hasMoreTokens();
    }

    /**
     * Find a DTO field by JSON key, respecting @FieldName annotation
     */
    private Field findField(Class<?> dtoType, String key) {
        for (Field f : dtoType.getDeclaredFields()) {
            FieldName ann = f.getAnnotation(FieldName.class);
            if (ann != null && ann.override().equals(key)) {
                return f;
            }
            if (f.getName().equals(key)) {
                return f;
            }
        }
        return null;
    }

    /**
     * Cast a parsed value to the target field type
     */
    private Object castValue(Object value, Class<?> fieldType, Field fieldContext) {
        if (value == null) {
            return null;
        }

        // Simple types
        if (isSimpleType(fieldType)) {
            return castToSimpleType(value.toString(), fieldType);
        }

        // Arrays
        if (fieldType.isArray()) {
            return castToArray(value, fieldType);
        }

        // Collections (List, Set, etc.)
        if (Collection.class.isAssignableFrom(fieldType)) {
            return castToCollection(value, fieldType, fieldContext);
        }

        // Nested objects
        if (value instanceof Map) {
            return castToObject((Map<String, Object>) value, fieldType);
        }

        return value;
    }

    /**
     * Cast to array type
     */
    private Object castToArray(Object value, Class<?> arrayType) {
        Class<?> componentType = arrayType.getComponentType();
        if (!(value instanceof List)) {
            throw new IllegalArgumentException("Expected list for array field");
        }

        List<?> list = (List<?>) value;
        Object[] arr = (Object[]) java.lang.reflect.Array.newInstance(componentType, list.size());
        for (int i = 0; i < list.size(); i++) {
            arr[i] = castValue(list.get(i), componentType, null);
        }
        return arr;
    }

    /**
     * Cast to collection type (List, Set, etc.)
     */
    private Collection<?> castToCollection(Object value, Class<?> collectionType, Field fieldContext) {
        if (!(value instanceof List)) {
            throw new IllegalArgumentException("Expected list for collection field");
        }

        List<?> list = (List<?>) value;

        // Infer element type from generic parameters
        Class<?> elementType = Object.class;
        if (fieldContext != null) {
            Type genericType = fieldContext.getGenericType();
            if (genericType instanceof ParameterizedType) {
                Type[] typeArgs = ((ParameterizedType) genericType).getActualTypeArguments();
                if (typeArgs.length > 0 && typeArgs[0] instanceof Class) {
                    elementType = (Class<?>) typeArgs[0];
                }
            }
        }

        List<Object> result = new ArrayList<>();
        for (Object elem : list) {
            result.add(castValue(elem, elementType, null));
        }

        return result;
    }

    /**
     * Cast to nested object (Map to DTO instance)
     */
    private Object castToObject(Map<String, Object> objectMap, Class<?> targetType) {
        try {
            Object instance = targetType.getDeclaredConstructor().newInstance();
            for (Map.Entry<String, Object> entry : objectMap.entrySet()) {
                Field field = findField(targetType, entry.getKey());
                if (field != null) {
                    field.setAccessible(true);
                    Object castedValue = castValue(entry.getValue(), field.getType(), field);
                    field.set(instance, castedValue);
                }
            }
            return instance;
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize nested object: " + e.getMessage(), e);
        }
    }

    /**
     * Cast simple types (String, int, double, boolean, etc.)
     */
    private Object castToSimpleType(String value, Class<?> fieldType) {
        if (fieldType == String.class) {
            return value.replace("_", " ");
        } else if (fieldType == int.class || fieldType == Integer.class) {
            return Integer.parseInt(value);
        } else if (fieldType == long.class || fieldType == Long.class) {
            return Long.parseLong(value);
        } else if (fieldType == double.class || fieldType == Double.class) {
            return Double.parseDouble(value);
        } else if (fieldType == float.class || fieldType == Float.class) {
            return Float.parseFloat(value);
        } else if (fieldType == boolean.class || fieldType == Boolean.class) {
            return Boolean.parseBoolean(value);
        } else if (fieldType == char.class || fieldType == Character.class) {
            return value.replace("_", " ").charAt(0);
        } else if (fieldType == short.class || fieldType == Short.class) {
            return Short.parseShort(value);
        } else if (fieldType == byte.class || fieldType == Byte.class) {
            return Byte.parseByte(value);
        } else if (fieldType.isEnum()) {
            return Enum.valueOf((Class<Enum>) fieldType, value);
        }
        throw new IllegalArgumentException("Unsupported simple type: " + fieldType.getName());
    }

    /**
     * Check if a type is a simple/primitive type
     */
    private static boolean isSimpleType(Class<?> type) {
        if (type == null) return false;
        if (type.isPrimitive()) return true;
        if (type.isEnum()) return true;
        if (String.class.equals(type)) return true;
        if (Number.class.isAssignableFrom(type)) return true;
        if (Boolean.class.equals(type)) return true;
        if (Character.class.equals(type)) return true;
        return false;
    }
}

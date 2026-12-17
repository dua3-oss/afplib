package com.dua3.afp.generator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Element;

public final class ModelGenerator {
    private record Field(String name, String accessor, String type, boolean list, String documentation) {
        String member() {
            return "field" + accessor;
        }
    }

    private ModelGenerator() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("Usage: ModelGenerator <model.xml> <output directory>");
        }

        var xml = DocumentBuilderFactory.newInstance();
        xml.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        xml.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        xml.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Element model = xml.newDocumentBuilder().parse(Path.of(args[0]).toFile()).getDocumentElement();

        Path output = Path.of(args[1]);
        if (Files.exists(output)) {
            // Remove outputs for classes deleted from the model.
            try (var files = Files.walk(output)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(file);
                }
            }
        }
        for (Element pkg : elements(model).toList()) {
            String packageName = pkg.getAttribute("name");
            String factoryName = packageName.endsWith(".base") ? "BaseFactory" : "AfplibFactory";
            var directory = Files.createDirectories(output.resolve(packageName.replace('.', '/')));
            List<String> concreteClasses = new ArrayList<>();
            for (Element type : elements(pkg).toList()) {
                String name = type.getAttribute("name");
                String source = switch (type.getTagName()) {
                    case "class" -> {
                        if (!isAbstract(type)) {
                            concreteClasses.add(name);
                        }
                        yield modelClass(packageName, type);
                    }
                    case "enum" -> modelEnum(packageName, type);
                    default -> throw new IllegalArgumentException("Unknown model type " + type.getTagName());
                };
                Files.writeString(directory.resolve(name + ".java"), source);
            }
            Files.writeString(directory.resolve(factoryName + ".java"),
                    factory(packageName, factoryName, concreteClasses));
        }
    }

    private static String modelClass(String packageName, Element type) {
        String name = type.getAttribute("name");
        String parent = type.getAttribute("extends");
        String superclass = parent.isEmpty() ? "AfpObject" : parent;
        boolean abstractType = isAbstract(type);
        List<Field> fields = elements(type).map(ModelGenerator::field).toList();
        List<Field> values = fields.stream().filter(f -> !f.list()).toList();
        List<Field> lists = fields.stream().filter(Field::list).toList();
        var source = header(packageName);
        if (!fields.isEmpty()) {
            source.append("import org.jspecify.annotations.Nullable;\n");
        }
        if (!lists.isEmpty()) {
            source.append("import java.util.List;\n");
        }
        if (!values.isEmpty()) {
            source.append("import java.util.Map;\n");
        }
        if (packageName.endsWith(".afplib")) {
            source.append("import com.dua3.afp.lib.base.").append(superclass).append(";\n");
            if (!superclass.equals("AfpObject")) {
                source.append("import com.dua3.afp.lib.base.AfpObject;\n");
            }
        }
        source.append("\npublic ").append(abstractType ? "abstract " : "final ")
                .append("class ").append(name).append(" extends ").append(superclass).append(" {\n");

        for (Field field : fields) {
            if (field.list()) {
                String fieldType = qualifiedListType(packageName, field.type());
                source.append("    private @Nullable List<%s> %s;\n"
                        .formatted(fieldType, field.member()));
            } else {
                source.append("    private %s %s;\n".formatted(nullableType(field.type()), field.member()));
            }
        }
        for (Field field : fields) {
            source.append('\n');
            if (!field.documentation().isEmpty()) {
                source.append("    /** %s */\n".formatted(field.documentation()));
            }
            String fieldType = field.list() ? "List<" + qualifiedListType(packageName, field.type()) + ">" : nullableType(field.type());
            source.append("""
                        public %s get%s() {
                    """.formatted(fieldType, field.accessor()));
            if (field.list()) {
                source.append("""
                                if (%1$s == null) {
                                    %1$s = containmentList();
                                }
                        """.formatted(field.member()));
            }
            source.append("""
                            return %s;
                        }
                    """.formatted(field.member()));
            if (!field.list()) {
                source.append("""
                        
                            public void set%s(%s value) {
                                %s = value;
                            }
                        """.formatted(field.accessor(), fieldType, field.member()));
            }
        }
        if (!values.isEmpty()) {
            source.append("""
                    
                        @Override
                        protected void collectAttributes(Map<String, @Nullable Object> attributes) {
                            super.collectAttributes(attributes);
                    """);
            for (Field field : values) {
                source.append("        attributes.put(%s, %s);\n".formatted(quote(field.name()), field.member()));
            }
            source.append("    }\n");
        }
        if (!lists.isEmpty()) {
            source.append("""
                    
                        @Override
                        protected void collectChildLists(List<List<? extends AfpObject>> children) {
                            super.collectChildLists(children);
                    """);
            for (Field field : lists) {
                source.append("        children.add(%1$s == null ? List.of() : %1$s);\n".formatted(field.member()));
            }
            source.append("    }\n");
        }
        if (!abstractType) {
            source.append("""
                    
                        @Override
                        protected AfpObject newInstance() {
                            return new %s();
                        }
                    """.formatted(name));
        }
        if (!fields.isEmpty()) {
            source.append("""
                    
                        @Override
                        protected void copyInto(AfpObject target) {
                            super.copyInto(target);
                            %s copy = (%s) target;
                    """.formatted(name, name));
            for (Field field : fields) {
                String member = field.member();
                if (field.list()) {
                    source.append("""
                                    if (%1$s != null && !%1$s.isEmpty()) {
                                        copyChildren(%1$s, copy.get%2$s());
                                    }
                            """.formatted(member, field.accessor()));
                } else if (field.type().equals("byte[]")) {
                    source.append("        copy.%s = %s == null ? null : %s.clone();\n"
                            .formatted(member, member, member));
                } else {
                    source.append("        copy.%s = %s;\n".formatted(member, member));
                }
            }
            source.append("    }\n");
        }
        return source.append("}\n").toString();
    }

    private static String qualifiedListType(String packageName, String type) {
        if (packageName.endsWith(".afplib") && type.equals("Triplet")) {
            return "com.dua3.afp.lib.base.Triplet";
        }
        return type;
    }

    private static String nullableType(String type) {
        return switch (type) {
            case "int", "long", "boolean", "byte", "short", "char", "float", "double" -> type;
            case "byte[]" -> "byte @Nullable []";
            case "java.nio.charset.Charset" -> "java.nio.charset.@Nullable Charset";
            default -> "@Nullable " + type;
        };
    }

    private static String modelEnum(String packageName, Element type) {
        String name = type.getAttribute("name");
        List<Element> constants = elements(type).toList();
        if (name.equals("SFName")) {
            return sfNameEnum(packageName, constants);
        }
        var source = header(packageName).append("import java.util.List;\nimport org.jspecify.annotations.Nullable;\n\n")
                .append("public enum ").append(name).append(" {\n");
        for (Element constant : constants) {
            String identifier = constant.getAttribute("name");
            String literal = constant.hasAttribute("literal") ? constant.getAttribute("literal") : identifier;
            source.append("    %s(%s, %s)%s\n".formatted(identifier, constant.getAttribute("value"), quote(literal),
                    constant == constants.getLast() ? ";" : ","));
        }
        if (constants.isEmpty()) {
            source.append("    ;\n");
        }
        source.append('\n');
        for (Element constant : constants) {
            source.append("    public static final int %s_VALUE = %s;\n"
                    .formatted(constant.getAttribute("name"), constant.getAttribute("value")));
        }
        source.append("""
                
                    public static final List<%1$s> VALUES = List.of(values());
                
                    private final int value;
                    private final String literal;
                
                    %1$s(int value, String literal) {
                        this.value = value;
                        this.literal = literal;
                    }
                
                    public static @Nullable %1$s get(int value) {
                        for (%1$s entry : VALUES) {
                            if (entry.value == value) {
                                return entry;
                            }
                        }
                        return null;
                    }
                
                    public static @Nullable %1$s get(@Nullable String literal) {
                        for (%1$s entry : VALUES) {
                            if (entry.literal.equals(literal)) {
                                return entry;
                            }
                        }
                        return null;
                    }
                
                    public static @Nullable %1$s getByName(@Nullable String name) {
                        return get(name);
                    }
                
                    public int getValue() {
                        return value;
                    }
                
                    public String getName() {
                        return literal;
                    }
                
                    public String getLiteral() {
                        return literal;
                    }
                
                    @Override
                    public String toString() {
                        return literal;
                    }
                }
                """.formatted(name));
        return source.toString();
    }

    private static String sfNameEnum(String packageName, List<Element> constants) {
        var source = header(packageName).append("\npublic enum SFName {\n");
        for (Element constant : constants) {
            source.append("    %s(%s)%s\n".formatted(constant.getAttribute("name"), constant.getAttribute("value"),
                    constant == constants.getLast() ? ";" : ","));
        }
        source.append("""

                    private final int value;

                    SFName(int value) {
                        this.value = value;
                    }

                    public int getValue() {
                        return value;
                    }

                    public static SFName valueOf(int value) {
                        return switch (value) {
                """);
        for (Element constant : constants) {
            source.append("            case %s -> %s;\n"
                    .formatted(constant.getAttribute("value"), constant.getAttribute("name")));
        }
        return source.append("""
                            default -> throw new IllegalArgumentException("Unknown structured field ID: 0x"
                                    + Integer.toHexString(value));
                        };
                    }
                }
                """).toString();
    }

    private static String factory(String packageName, String name, List<String> classes) {
        var source = header(packageName).append("""
                
                public final class %1$s {
                    public static final %1$s INSTANCE = new %1$s();
                
                    private %1$s() {
                    }
                """.formatted(name));
        for (String type : classes) {
            source.append("""
                    
                        public %1$s create%1$s() {
                            return new %1$s();
                        }
                    """.formatted(type));
        }
        return source.append("}\n").toString();
    }

    private static Field field(Element element) {
        String name = element.getAttribute("name");
        String accessor = element.hasAttribute("accessor")
                ? element.getAttribute("accessor") : name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
        boolean list = switch (element.getTagName()) {
            case "value" -> false;
            case "list" -> true;
            default -> throw new IllegalArgumentException("Unknown field kind " + element.getTagName());
        };
        String documentation = element.hasAttribute("required")
                ? (Boolean.parseBoolean(element.getAttribute("required")) ? "Mandatory" : "Optional")
                + " AFP field, " + element.getAttribute("length") + " length."
                : "";
        return new Field(name, accessor, element.getAttribute("type"), list, documentation);
    }

    private static boolean isAbstract(Element type) {
        return Boolean.parseBoolean(type.getAttribute("abstract"));
    }

    private static Stream<Element> elements(Element parent) {
        var children = new ArrayList<Element>();
        for (var child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element element) {
                children.add(element);
            }
        }
        return children.stream();
    }

    private static StringBuilder header(String packageName) {
        return new StringBuilder("// Generated by ModelGenerator from afp-java-model.xml.\n")
                .append("package ").append(packageName).append(";\n\n");
    }

    private static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}

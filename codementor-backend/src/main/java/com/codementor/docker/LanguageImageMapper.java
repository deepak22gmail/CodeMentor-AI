package com.codementor.docker;

import lombok.Getter;
import java.util.Map;

/**
 * Maps each supported language to its Docker image, file extension,
 * compile command (nullable), and run command.
 */
public class LanguageImageMapper {

    @Getter
    public static class LanguageConfig {
        private final String dockerImage;
        private final String fileExtension;
        private final String fileName;
        private final String[] compileCommand;   // null if interpreted
        private final String[] runCommand;

        public LanguageConfig(String dockerImage, String fileExtension, String fileName,
                              String[] compileCommand, String[] runCommand) {
            this.dockerImage    = dockerImage;
            this.fileExtension  = fileExtension;
            this.fileName       = fileName;
            this.compileCommand = compileCommand;
            this.runCommand     = runCommand;
        }

        public boolean isCompiled() {
            return compileCommand != null;
        }
    }

    private static final Map<String, LanguageConfig> LANGUAGE_MAP = Map.ofEntries(

        Map.entry("python", new LanguageConfig(
            "python:3.11-alpine",
            ".py", "Main.py",
            null,
            new String[]{"python", "Main.py"}
        )),

        Map.entry("javascript", new LanguageConfig(
            "node:20-alpine",
            ".js", "Main.js",
            null,
            new String[]{"node", "Main.js"}
        )),

        Map.entry("java", new LanguageConfig(
            "eclipse-temurin:17",
            ".java", "Main.java",
            new String[]{"javac", "Main.java"},
            new String[]{"java", "Main"}
        )),

        Map.entry("c", new LanguageConfig(
            "gcc:13-bookworm",
            ".c", "main.c",
            new String[]{"gcc", "-o", "main", "main.c"},
            new String[]{"./main"}
        )),

        Map.entry("cpp", new LanguageConfig(
            "gcc:13-bookworm",
            ".cpp", "main.cpp",
            new String[]{"g++", "-o", "main", "main.cpp"},
            new String[]{"./main"}
        )),

        Map.entry("go", new LanguageConfig(
            "golang:1.21-alpine",
            ".go", "main.go",
            new String[]{"go", "build", "-o", "main", "main.go"},
            new String[]{"./main"}
        )),

        Map.entry("rust", new LanguageConfig(
            "rust:1.74-slim",
            ".rs", "main.rs",
            new String[]{"rustc", "-o", "main", "main.rs"},
            new String[]{"./main"}
        )),

        Map.entry("kotlin", new LanguageConfig(
            "zenika/kotlin:latest",
            ".kt", "Main.kt",
            new String[]{"kotlinc", "Main.kt", "-include-runtime", "-d", "main.jar"},
            new String[]{"java", "-jar", "main.jar"}
        )),

        Map.entry("php", new LanguageConfig(
            "php:8.2-cli-alpine",
            ".php", "main.php",
            null,
            new String[]{"php", "main.php"}
        )),

        Map.entry("csharp", new LanguageConfig(
            "mcr.microsoft.com/dotnet/sdk:8.0",
            ".cs", "Main.cs",
            new String[]{"dotnet-script", "Main.cs"},
            null  // dotnet-script compiles + runs in one step
        ))
    );

    public static LanguageConfig getConfig(String language) {
        String key = language.toLowerCase().trim();
        LanguageConfig config = LANGUAGE_MAP.get(key);
        if (config == null) {
            throw new IllegalArgumentException("Unsupported language: " + language
                + ". Supported: " + LANGUAGE_MAP.keySet());
        }
        return config;
    }

    public static boolean isSupported(String language) {
        return LANGUAGE_MAP.containsKey(language.toLowerCase().trim());
    }
}

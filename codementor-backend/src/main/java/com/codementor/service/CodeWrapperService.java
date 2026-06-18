package com.codementor.service;

import org.springframework.stereotype.Service;

@Service
public class CodeWrapperService {

    public String wrap(String code, String language) {

        if (code == null || code.isBlank()) {
            return code;
        }

        switch (language.toLowerCase()) {

            case "java":
                return wrapJava(code);

            case "c":
                return wrapC(code);

            case "cpp":
                return wrapCpp(code);

            default:
                return code;
        }
    }

    private String wrapJava(String code) {

        if (code.contains("class Main")) {
            return code;
        }

        return """
                public class Main {

                    public static void main(String[] args) {

                """
                + code +
                """

                    }

                }
                """;
    }

    private String wrapC(String code) {

        if (code.contains("main(")) {
            return code;
        }

        return """
                #include <stdio.h>

                int main() {

                """
                + code +
                """

                    return 0;
                }
                """;
    }

    private String wrapCpp(String code) {

        if (code.contains("main(")) {
            return code;
        }

        return """
                #include <iostream>
                using namespace std;

                int main() {

                """
                + code +
                """

                    return 0;
                }
                """;
    }
}
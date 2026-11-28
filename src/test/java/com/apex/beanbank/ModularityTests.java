package com.apex.beanbank;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularityTests {

    @Test
    void verifyModuleBoundaries() {
        ApplicationModules modules = ApplicationModules.of(BeanbankApplication.class);

        // Prints discovered modules and their exposed vs. internal types to the console
        modules.forEach(System.out::println);

        // Fails the test if any module violates Spring Modulith encapsulation rules
        modules.verify();
    }

    @Test
    void generateModuleDocumentation() {
        ApplicationModules modules = ApplicationModules.of(BeanbankApplication.class);

        // Generates PlantUML component diagrams & AsciiDoc canvases in target/spring-modulith-docs
        new Documenter(modules)
                .writeModulesAsPlantUml()
                .writeIndividualModulesAsPlantUml();
    }
}

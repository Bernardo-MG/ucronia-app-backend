
package com.bernardomg.association.test.architecture.test;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
        packages = { "com.bernardomg.association", "com.bernardomg.async", "com.bernardomg.exception",
                "com.bernardomg.jpa", "com.bernardomg.settings", "com.bernardomg.asset" },
        importOptions = ImportOption.DoNotIncludeTests.class)
class TestModulesArchitectureRules {

    @ArchTest
    static final ArchRule module_dependencies_are_respected = layeredArchitecture().consideringAllDependencies()

        // Profile modules
        .layer("Profiles")
        .definedBy("com.bernardomg.association.profile..")
        .layer("Members")
        .definedBy("com.bernardomg.association.member..")
        .layer("Sponsors")
        .definedBy("com.bernardomg.association.sponsor..")
        .layer("Guests")
        .definedBy("com.bernardomg.association.guest..")
        .layer("Keys")
        .definedBy("com.bernardomg.association.key..")

        .layer("Transactions")
        .definedBy("com.bernardomg.association.transaction..")
        .layer("Fees")
        .definedBy("com.bernardomg.association.fee..")
        .layer("Calendar")
        .definedBy("com.bernardomg.association.calendar..")
        .layer("Activity")
        .definedBy("com.bernardomg.association.calendar.activity..")

        // Security modules
        .layer("Users")
        .definedBy("com.bernardomg.association.security.user..")
        .layer("Account")
        .definedBy("com.bernardomg.association.security.account..")
        .layer("Session")
        .definedBy("com.bernardomg.association.security.session..")

        // Misc modules
        .layer("Settings")
        .definedBy("com.bernardomg.settings..")
        .layer("Contact info")
        .definedBy("com.bernardomg.association.contacts..")
        .layer("Assets")
        .definedBy("com.bernardomg.asset..")

        // Library modules
        .layer("Library authors")
        .definedBy("com.bernardomg.association.library.author..")
        .layer("Library books")
        .definedBy("com.bernardomg.association.library.book..")
        .layer("Library book types")
        .definedBy("com.bernardomg.association.library.booktype..")
        .layer("Library game systems")
        .definedBy("com.bernardomg.association.library.gamesystem..")
        .layer("Library publisher")
        .definedBy("com.bernardomg.association.library.publisher..")
        .layer("Library lending")
        .definedBy("com.bernardomg.association.library.lending..")
        .layer("Library configuration")
        .definedBy("com.bernardomg.association.library.configuration..")

        .whereLayer("Profiles")
        // TODO: library shouldn't have access
        .mayOnlyBeAccessedByLayers("Guests", "Sponsors", "Members", "Fees", "Library books", "Library configuration",
            "Users", "Account", "Keys")
        .whereLayer("Members")
        .mayOnlyBeAccessedByLayers("Fees", "Session")
        .whereLayer("Sponsors")
        .mayNotBeAccessedByAnyLayer()
        .whereLayer("Guests")
        .mayNotBeAccessedByAnyLayer()
        .whereLayer("Keys")
        .mayOnlyBeAccessedByLayers("Members")
        .whereLayer("Transactions")
        .mayNotBeAccessedByAnyLayer()
        .whereLayer("Fees")
        .mayOnlyBeAccessedByLayers("Members")
        .whereLayer("Calendar")
        .mayNotBeAccessedByAnyLayer()
        .whereLayer("Activity")
        .mayNotBeAccessedByAnyLayer()

        // Security modules
        .whereLayer("Users")
        .mayOnlyBeAccessedByLayers("Fees", "Account", "Session")
        .whereLayer("Account")
        .mayOnlyBeAccessedByLayers("Session")
        .whereLayer("Session")
        .mayOnlyBeAccessedByLayers("Activity")

        // Misc modules
        .whereLayer("Settings")
        .mayOnlyBeAccessedByLayers("Contact info")
        .whereLayer("Contact info")
        .mayNotBeAccessedByAnyLayer()
        .whereLayer("Assets")
        .mayNotBeAccessedByAnyLayer()

        // Library modules
        .whereLayer("Library authors")
        .mayOnlyBeAccessedByLayers("Library books", "Library configuration")
        .whereLayer("Library books")
        .mayOnlyBeAccessedByLayers("Library lending", "Library configuration")
        .whereLayer("Library book types")
        .mayOnlyBeAccessedByLayers("Library books", "Library configuration")
        .whereLayer("Library game systems")
        .mayOnlyBeAccessedByLayers("Library books", "Library configuration")
        .whereLayer("Library publisher")
        .mayOnlyBeAccessedByLayers("Library books", "Library configuration")
        .whereLayer("Library lending")
        .mayOnlyBeAccessedByLayers("Library books", "Library configuration");

}

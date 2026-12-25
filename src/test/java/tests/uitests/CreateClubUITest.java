package tests.uitests;

import com.codeborne.selenide.Configuration;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;

public class CreateClubUITest {

    String username;
    String password;
    String bookTitle;
    String bookAuthors;
    Integer publicationYear;
    String description;
    String telegramChatLink;


    @BeforeAll
    static void beforeAll() {
        Configuration.browserSize = "1920x1080";

        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.password_manager_leak_detection", false);
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        Configuration.browserCapabilities = options;
    }

    @BeforeEach
    public void prepareTestData() {
        Faker faker = new Faker();
        username = faker.name().firstName();
        password = "12345";
        bookTitle = faker.book().title();
        bookAuthors = faker.book().author();
        publicationYear = faker.number().numberBetween(1800, 2026);
        description = faker.lorem().sentence();
        telegramChatLink = "https://t.me/test_chat_" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    public void cantLeaveClubAsAdminTest() {
        open("https://book-club.qa.guru/signup");
        $("[data-testid=username-input]").setValue(username);
        $("[data-testid=password-input]").setValue(password);
        $("[data-testid=confirm-password-input]").setValue(password).pressEnter();
        $("[data-testid=signup-button]").should(disappear);

        $("[data-testid=create-club-link]").click();
        $("#bookTitle").setValue(bookTitle);
        $("#bookAuthors").setValue(bookAuthors);
        $("#publicationYear").setValue(publicationYear.toString());
        $("#description").setValue(description);
        $("#telegramChatLink").setValue(telegramChatLink).pressEnter();

        $(".search-input").shouldBe(visible);
        $(".search-input").setValue(bookTitle).pressEnter();
        $(".clubs-list").shouldBe(visible);
        $(byText(bookTitle)).shouldBe(visible);
        $(".clubs-list").$(byText(bookTitle))
                .parent().parent().$(".open-btn").click();

        $(".club-content").shouldBe(visible);
        $(".leave-btn").click();
        confirm();
        $(".error").shouldHave(text("Не удалось покинуть клуб"));

    }
}

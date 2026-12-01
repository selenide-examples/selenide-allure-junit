package org.selenide.examples;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.junit5.TextReportExtension;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.CollectionCondition.sizeLessThan;
import static com.codeborne.selenide.CollectionCondition.texts;
import static com.codeborne.selenide.Condition.attributeMatching;
import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

@ExtendWith(TextReportExtension.class)
class SelenideUsersTest {

  @BeforeEach
  public void setUp() {
    SelenideLogger.addListener("AllureSelenide", new AllureSelenide().screenshots(true).savePageSource(true));
    open();
  }

  @Test
  void showsAllUsersCategories() {
    open("https://selenide.org/users.html");
    $$("#user-tags a:not([data-tag=all])").first(5)
      .shouldHave(texts("usa", "europe", "asia", "estonia", "ukraine"));
  }

  @ParameterizedTest(name = "#{index}. Let's search [{argumentsWithNames}]")
  @ValueSource(strings = {"usa", "ukraine", "europe", "estonia"})
  void userCanSearchAnyKeyword(String tag) {
    open("https://selenide.org");
    $(".site-footer").find(byText("Who uses Selenide")).click();
    ElementsCollection users = $$("#selenide-users .user-card:not([hidden])");
    users.shouldHave(sizeGreaterThan(165));

    $$("#user-tags a:not([data-tag=all])")
      .shouldHave(sizeGreaterThan(7))
      .findBy(text(tag))
      .click();

    users.shouldHave(size($$("#selenide-users .user-card[data-tags~=" + tag + "]").size()), Duration.ofSeconds(10));
    users.filterBy(not(attributeMatching("data-tags", "(.* )?" + tag + "( .*)?"))).shouldHave(size(0));
    users.shouldHave(sizeGreaterThan(5));
    users.shouldHave(sizeLessThan(100));

    $("#user-tags a[data-tag=all]").shouldHave(text("all")).click();
    users.shouldHave(sizeGreaterThan(165));
  }
}

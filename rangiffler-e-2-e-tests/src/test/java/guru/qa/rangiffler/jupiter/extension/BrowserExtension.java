package guru.qa.rangiffler.jupiter.extension;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.logevents.SelenideLogger;
import guru.qa.rangiffler.config.Config;
import io.qameta.allure.Allure;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.io.ByteArrayInputStream;

public class BrowserExtension implements
    BeforeEachCallback,
    AfterEachCallback,
    TestExecutionExceptionHandler,
    LifecycleMethodExecutionExceptionHandler {

  private final static String BROWSER;
  private final static Config CFG = Config.getInstance();

  static {
    BROWSER = System.getenv("BROWSER") == null ? "chrome" : System.getenv("BROWSER");
    Configuration.browser = BROWSER;
    Configuration.timeout = 8000;
    Configuration.pageLoadStrategy = "eager";
    Configuration.baseUrl = CFG.frontUrl();

    boolean isRemote = "docker".equals(System.getProperty("test.env"));
    if (isRemote) {
      Configuration.remote = "http://selenoid:4444/wd/hub";
    }
    if (BROWSER.equals("chrome")) {
      Configuration.browserVersion = "145" + (isRemote ? ".0" : "");
      Configuration.browserCapabilities = new ChromeOptions()
              .addArguments("--no-sandbox")
              .addArguments("--accept-lang=en_US")
              .addArguments("--disable-web-security");
    } else if (BROWSER.equals("firefox")) {
      Configuration.browserVersion = "148" + (isRemote ? ".0" : "");
      Configuration.browserCapabilities = new FirefoxOptions()
              .addArguments("--no-sandbox");
    } else {
      throw new RuntimeException("Не поддерживается запуск тестов в браузере: " + BROWSER);
    }
  }

  @Override
  public void afterEach(ExtensionContext context) throws Exception {
    if (WebDriverRunner.hasWebDriverStarted()) {
      Selenide.closeWebDriver();
    }
  }

  @Override
  public void beforeEach(ExtensionContext context) throws Exception {
    SelenideLogger.addListener("Allure-selenide", new AllureSelenide()
            .savePageSource(false)
            .screenshots(false)
    );
  }

  @Override
  public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
    doScreenshot();
    throw throwable;
  }

  @Override
  public void handleBeforeEachMethodExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
    doScreenshot();
    throw throwable;
  }

  @Override
  public void handleAfterEachMethodExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
    doScreenshot();
    throw throwable;
  }

  private static void doScreenshot() {
    if (WebDriverRunner.hasWebDriverStarted()) {
      Allure.addAttachment(
          "Screen on fail",
          new ByteArrayInputStream(
              ((TakesScreenshot) WebDriverRunner.getWebDriver()).getScreenshotAs(OutputType.BYTES)
          )
      );
    }
  }
}
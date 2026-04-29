import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;

public class InzhenerkaLoginTest {
    @BeforeAll
    public static void setUp() {
        Properties properties = new Properties();
        // Эта строка скачает нужный ChromeDriver под версию Chrome 144
        WebDriverManager.chromedriver().setup();

        // Указываем браузер (хотя Selenide может догадаться сам, но лучше явно)
        Configuration.browser = "chrome";
        // Можно добавить опции для "безголовости", если запускаешь на сервере, но локально можно убрать
        // Configuration.headless = false;
        try {
            properties.load(new FileInputStream("src/test/resources/selenide.properties"));
            Configuration.browser = properties.getProperty("selenide.browser");
            Configuration.startMaximized = Boolean.parseBoolean(properties.getProperty("selenide.startMaximized"));
            Configuration.headless = Boolean.parseBoolean(properties.getProperty("selenide.headless"));
            Configuration.remote = properties.getProperty("selenide.remote");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void loginTest() {
        String login = "admin";
        String password = "admin123";

        // Открыть страницу входа
        open("http://qa-stand-login.inzhenerka.tech/login");

        // проверяем видимость полей и кнопок
        $x("//*[@id='username']").shouldBe(visible);
        $(By.name("password")).shouldBe(visible);
        $x("//button[text()='Войти']").shouldBe(visible).shouldHave(text("Войти"));


        // Ввод логина (css селектор)
        $("#username").setValue(login);

        // Ввод пароля ( by-селектор)
        $(By.name("password")).setValue(password);

        // Нажатие кнопки входа ( селектор XPath )
        $x("//button[text()='Войти']").click();

        // проверим , что после входа отображается корректный пользователь

        $x("//h2[contains(@class, 'title')]").shouldHave(text("Привет, " + login));

        // Выход из системы
        $(".mb-3").click();

        // после выхода проверим что отображается опять форма входа
        $x("//div[@class=\"card shadow\"]").shouldBe(visible);
    }

    @Test// тест на баг со входом по пустым полям формы
    public void loginEmptyTest() {

        // Открыть страницу входа
        open("http://qa-stand-login.inzhenerka.tech/login");

        // Нажатие кнопки входа
        $("button[type='submit']").click();

        // Вариант А: Проверяем наличие сообщения об ошибке
        $("#error-message").shouldHave(text("Логин и пароль обязательны"));
    }
}
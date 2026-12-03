package com.example.demo.e2e;

import com.example.demo.domain.Course;
import com.example.demo.dto.RegisterForm;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.UUID;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PlaywrightE2ETest {

    private static final String PASSWORD = "Passw0rd!";

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private CourseRepository courseRepository;

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    private String username;
    private Course course;

    @BeforeAll
    void setUp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        username = "e2e_" + suffix;
        RegisterForm form = new RegisterForm();
        form.setUsername(username);
        form.setFirstName("Тест");
        form.setLastName("Автотестов");
        form.setEmail(username + "@example.com");
        form.setPassword(PASSWORD);
        form.setConfirmPassword(PASSWORD);
        userService.register(form);

        Course c = new Course();
        c.setTitle("E2E курс " + suffix);
        c.setDescription("Создан автотестом");
        c.setEnrollUntil(LocalDate.now().plusDays(30));
        course = courseRepository.save(c);

        boolean headed = Boolean.getBoolean("e2e.headed");
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(!headed)
                .setSlowMo(headed ? 400 : 0));
    }

    @AfterAll
    void tearDown() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
        userRepository.findByUsername(username).ifPresent(u -> {
            studentRepository.findByUserId(u.getId()).ifPresent(s -> studentRepository.deleteById(s.getId()));
            userRepository.deleteById(u.getId());
        });
        if (course != null && course.getId() != null) {
            courseRepository.deleteById(course.getId());
        }
    }

    @BeforeEach
    void openBrowserContext() {
        context = browser.newContext(new Browser.NewContextOptions().setLocale("ru-RU"));
        page = context.newPage();
        page.setDefaultTimeout(10_000);
    }

    @AfterEach
    void closeBrowserContext() {
        context.close();
    }

    @Test
    @DisplayName("Основной сценарий: главная -> вход -> запись на курс -> Мои курсы -> выход")
    void userCanLoginEnrollInCourseAndLogout() {
        page.navigate(url("/"));
        assertThat(page.locator("h1")).containsText("Система записи на факультативы");
        assertThat(navLoginLink()).isVisible();
        assertThat(navLogoutButton()).hasCount(0);

        navLoginLink().click();
        assertThat(page).hasURL(Pattern.compile(".*/login(\\?.*)?$"));
        assertThat(page.locator("h3")).hasText("Вход");

        page.fill("input[name=username]", username);
        page.fill("input[name=password]", PASSWORD);
        page.click("form[action='/login'] button[type=submit]");

        assertThat(page).hasURL(Pattern.compile(".*/$"));
        assertThat(navLogoutButton()).hasText("Выйти [" + username + "]");
        assertThat(navLoginLink()).hasCount(0);

        page.locator("nav a[href='/courses']").click();
        Locator catalogRow = rowWithText(course.getTitle());
        assertThat(catalogRow).isVisible();
        catalogRow.locator("a[href^='/enroll']").click();

        assertThat(page).hasURL(Pattern.compile(".*/enroll\\?courseId=" + course.getId() + "$"));
        page.click("form[action='/enroll'] button[type=submit]");
        assertThat(page.locator(".alert-success")).containsText("Вы записаны на курс");

        page.locator("nav a[href='/my']").click();
        Locator myRow = rowWithText(course.getTitle());
        assertThat(myRow).isVisible();
        assertThat(myRow).containsText("Идёт обучение");

        navLogoutButton().click();
        assertThat(page).hasURL(Pattern.compile(".*/login\\?logout$"));
        assertThat(page.locator(".alert-success")).containsText("Вы вышли из системы");
        assertThat(navLogoutButton()).hasCount(0);
        assertThat(navLoginLink()).isVisible();
    }

    @Test
    @DisplayName("Гость видит каталог, но записаться не может")
    void guestCanBrowseCatalogButCannotEnroll() {
        page.navigate(url("/courses"));
        assertThat(page.locator(".alert-info")).containsText("Каталог можно смотреть без входа");

        Locator row = rowWithText(course.getTitle());
        assertThat(row).isVisible();
        assertThat(row.locator("a[href^='/enroll']")).hasCount(0);
        assertThat(row.locator("a[href='/login']")).isVisible();

        page.navigate(url("/enroll"));
        assertThat(page).hasURL(Pattern.compile(".*/login(\\?.*)?$"));
    }

    @Test
    @DisplayName("Серверная валидация: ошибки показываются рядом с полями регистрации")
    void registrationShowsServerValidationErrors() {
        page.navigate(url("/register"));
        page.fill("input[name=username]", "ab");
        page.fill("input[name=firstName]", "Тест");
        page.fill("input[name=lastName]", "Тестов");
        page.fill("input[name=email]", "bad-email");
        page.fill("input[name=password]", "123");
        page.fill("input[name=confirmPassword]", "123");

        page.evaluate("document.getElementById('regForm').noValidate = true");
        page.click("#regForm button[type=submit]");

        assertThat(page).hasURL(Pattern.compile(".*/register$"));
        assertThat(invalidFeedback("Логин должен быть от 3 до 50 символов")).isVisible();
        assertThat(invalidFeedback("Некорректный email")).isVisible();
        assertThat(invalidFeedback("Пароль должен быть от 6 до 72 символов")).isVisible();
        assertThat(page.locator("input[name=username]")).hasValue("ab");
    }

    @Test
    @DisplayName("Студент не может открыть админ-панель: страница 403")
    void studentCannotOpenAdminPanel() {
        page.navigate(url("/login"));
        page.fill("input[name=username]", username);
        page.fill("input[name=password]", PASSWORD);
        page.click("form[action='/login'] button[type=submit]");
        assertThat(navLogoutButton()).isVisible();

        Response response = page.navigate(url("/students"));
        assertEquals(403, response.status());
        assertThat(page.locator("h1")).hasText("403");
        assertThat(page.locator("h4")).hasText("Доступ запрещён");

        assertThat(page.locator("nav a[href='/students']")).hasCount(0);
        assertThat(page.locator("nav a[href='/teachers']")).hasCount(0);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private Locator navLoginLink() {
        return page.locator("nav a[href='/login']");
    }

    private Locator navLogoutButton() {
        return page.locator("nav form[action='/logout'] button");
    }

    private Locator rowWithText(String text) {
        return page.locator("table tbody tr", new Page.LocatorOptions().setHasText(text));
    }

    private Locator invalidFeedback(String text) {
        return page.locator(".invalid-feedback", new Page.LocatorOptions().setHasText(text));
    }
}

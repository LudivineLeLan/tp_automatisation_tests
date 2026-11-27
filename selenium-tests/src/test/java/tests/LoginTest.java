package tests;

import config.DriverFactory;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.LoginPage;

import java.time.Duration;

public class LoginTest {

    private WebDriver driver;
    private LoginPage loginPage;
    private WebDriverWait wait;
    private Duration duration = Duration.ofSeconds(10);

    @BeforeEach
    void setup() {
        driver = DriverFactory.createDriver();
        wait = new WebDriverWait(driver, duration);
        loginPage = new LoginPage(driver);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }


    @Test
    void login_failure() {
        loginPage.open();
        loginPage.login("admin", "wrong");

        Assertions.assertTrue(
                loginPage.isErrorDisplayed()
        );
    }

    @Test
    void login_success_redirects_to_home() {
        loginPage.open();
        loginPage.login("test", "password"); // identifiants valides

        Assertions.assertTrue(
                loginPage.isRedirectedToHome(),
                "L'utilisateur devrait être redirigé vers la page d'accueil après une connexion réussie"
        );
    }

   @Test
    void add_book_after_login() {
        loginPage.open();
        loginPage.login("test", "password"); // identifiants valides

        Assertions.assertTrue(
                loginPage.isRedirectedToHome(),
                "L'utilisateur devrait être redirigé vers la page d'accueil après une connexion réussie"
        );
        driver.get ("http://localhost:4200/create");
        driver.findElement(By.name("titre")).sendKeys("Dune - test UI");
        driver.findElement(By.name("auteur")).sendKeys("Frank Herbert");
        driver.findElement(By.name("annee")).sendKeys("1965");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        Assertions.assertTrue(
                wait.until(ExpectedConditions.visibilityOfElementLocated
                        (By.xpath("//td[normalize-space()='Dune - test UI']")
                        )).isDisplayed(),
                "Le livre 'Dune - test UI' devrait être affiché dans la liste après l'ajout"
        );

    }
}

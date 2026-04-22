package utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class DOMSnapshot {

    private final WebDriver driver;

    public DOMSnapshot(WebDriver driver) {
        this.driver = driver;
    }

    public String capture() {
        return (String) ((JavascriptExecutor) driver)
                .executeScript("return document.body.outerHTML;");
    }

    public String captureInteractiveOnly() {
        return (String) ((JavascriptExecutor) driver)
                .executeScript(
                        "return Array.from(document.querySelectorAll(" +
                                "'input,button,a,select,textarea')).map(e=>e.outerHTML).join('\\n');"
                );
    }
}
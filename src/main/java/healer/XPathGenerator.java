package healer;

import org.openqa.selenium.By;

public class XPathGenerator {

    public static By generate(By by, String dom) {

        String v = by.toString().toLowerCase();

        if (v.contains("user") || v.contains("username")) {
            return By.xpath("//*[@id='user-name' or @name='user-name' or @type='text']");
        }

        if (v.contains("password")) {
            return By.xpath("//*[@type='password']");
        }

        if (v.contains("login")) {
            return By.xpath("//input[@type='submit' or contains(@value,'Login')]");
        }

        return By.xpath("//*");
    }
}
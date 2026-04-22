package core;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import org.openqa.selenium.*;

import healer.DomSimilarityHealer;
import healer.XPathGenerator;
import jsoup.healer.JsoupHealer;

public class SelfHealingDriver implements WebDriver {

    private final WebDriver driver;
    private final JsoupHealer jsoupHealer;
    private final DomSimilarityHealer domHealer;

    // 🔥 Thread-safe cache (important for stability)
    private static final Map<String, String> HEALING_CACHE = new ConcurrentHashMap<>();

    // retry config
    private static final int MAX_RETRY = 2;

    private final boolean llmEnabled;

    public SelfHealingDriver(WebDriver driver, boolean llmEnabled) {
        this.driver = driver;
        this.jsoupHealer = new JsoupHealer(driver);
        this.domHealer = new DomSimilarityHealer();
        this.llmEnabled = llmEnabled;
    }

    // =========================
    // MAIN HEALING LOGIC
    // =========================
    
    @Override
    public String getPageSource() {
        return driver.getPageSource();
    }
    @Override
    public WebElement findElement(By by) {

        String key = normalize(by);

        // 1. CACHE HIT (fast path)
        if (HEALING_CACHE.containsKey(key)) {
            By cachedBy = parseBy(HEALING_CACHE.get(key));
            return safeFind(cachedBy);
        }

        // 2. DIRECT CHECK (avoid exception)
        WebElement direct = safeFind(by);
        if (direct != null) return direct;

        String dom = driver.getPageSource();

        // =========================
        // 3. JSOUP HEALER
        // =========================
        HealingResult result = jsoupHealer.heal(by, dom);
        WebElement el = tryLocate(result, by);
        if (el != null) return el;

        // =========================
        // 4. DOM SIMILARITY HEALER
        // =========================
        result = domHealer.heal(by, dom);
        el = tryLocate(result, by);
        if (el != null) return el;

        // =========================
        // 5. XPATH FALLBACK (strong fallback)
        // =========================
        By xpath = XPathGenerator.generate(by, dom);
        el = safeFind(xpath);
        if (el != null) {
            saveHealing(by, xpath);
            return el;
        }

        throw new RuntimeException("Self-healing failed for: " + by);
    }

    // =========================
    // SAFE FIND WITH RETRY
    // =========================
    private WebElement safeFind(By by) {

        for (int i = 0; i < MAX_RETRY; i++) {
            try {
                List<WebElement> els = driver.findElements(by);
                if (!els.isEmpty()) {
                    return els.get(0);
                }
                Thread.sleep(300); // small wait for DOM stability
            } catch (Exception ignored) {}
        }
        return null;
    }

    // =========================
    // HEALING RESOLUTION
    // =========================
    private WebElement tryLocate(HealingResult result, By original) {

        if (result == null || !result.isHealed()) return null;

        By healedBy = parseBy(result.getHealedLocator());
        WebElement el = safeFind(healedBy);

        if (el != null) {
            saveHealing(original, healedBy);
            return el;
        }

        return null;
    }

    // =========================
    // CACHE LEARNING
    // =========================
    private void saveHealing(By original, By healed) {
        HEALING_CACHE.put(normalize(original), healed.toString());
    }

    private String normalize(By by) {
        return by.toString().toLowerCase().replace("by.", "").trim();
    }

    // =========================
    // ROBUST BY PARSER
    // =========================
    private By parseBy(String locator) {

        if (locator == null) return null;

        locator = locator.trim();

        if (locator.contains("id=")) {
            return By.id(locator.split("=", 2)[1]);
        }

        if (locator.contains("class=")) {
            return By.className(locator.split("=", 2)[1]);
        }

        if (locator.contains("xpath=")) {
            return By.xpath(locator.split("=", 2)[1]);
        }

        if (locator.contains("css=")) {
            return By.cssSelector(locator.split("=", 2)[1]);
        }

        return By.xpath(locator);
    }

    // =========================
    // WEB DRIVER DELEGATES
    // =========================
    @Override public void get(String url) { driver.get(url); }
    @Override public String getCurrentUrl() { return driver.getCurrentUrl(); }
    @Override public String getTitle() { return driver.getTitle(); }
    @Override public List<WebElement> findElements(By by) { return driver.findElements(by); }
    @Override public void close() { driver.close(); }
    @Override public void quit() { driver.quit(); }
    @Override public Set<String> getWindowHandles() { return driver.getWindowHandles(); }
    @Override public String getWindowHandle() { return driver.getWindowHandle(); }
    @Override public TargetLocator switchTo() { return driver.switchTo(); }
    @Override public Navigation navigate() { return driver.navigate(); }
    @Override public Options manage() { return driver.manage(); }
}
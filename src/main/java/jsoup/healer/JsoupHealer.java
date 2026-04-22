package jsoup.healer;

import core.HealingResult;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class JsoupHealer {

    private final WebDriver driver;

    public JsoupHealer(WebDriver driver) {
        this.driver = driver;
    }

    public HealingResult heal(By by, String domHtml) {

        try {
            Document doc = Jsoup.parse(domHtml);

            String target = normalize(by.toString());

            Element best = null;
            int bestScore = 0;
            String bestStrategy = null;

            for (Element el : doc.getAllElements()) {

                int score = 0;
                String strategy = null;

                String id = el.id() != null ? normalize(el.id()) : "";
                String cls = el.className() != null ? normalize(el.className()) : "";
                String text = el.text() != null ? normalize(el.text()) : "";

                // 🔥 improved fuzzy match
                if (!id.isEmpty() && similarity(target, id) > 0.6) {
                    score += 10;
                    strategy = "id=" + el.id();
                }

                if (!cls.isEmpty() && similarity(target, cls) > 0.6) {
                    score += 5;
                    strategy = "class=" + el.className();
                }

                if (!text.isEmpty() && target.contains(text)) {
                    score += 2;
                    strategy = "text=" + el.text();
                }

                if (score > bestScore) {
                    best = el;
                    bestScore = score;
                    bestStrategy = strategy;
                }
            }

            if (best != null && bestScore >= 5) {

                By healed = !best.id().isEmpty()
                        ? By.id(best.id())
                        : By.xpath("//*[contains(text(),'" + best.text() + "')]");

                return new HealingResult(
                        true,
                        healed.toString(),
                        bestStrategy,
                        by.toString(),
                        "JSOUP"
                );
            }

        } catch (Exception e) {
            return new HealingResult(false, null, null, by.toString(), "JSOUP");
        }

        return new HealingResult(false, null, null, by.toString(), "JSOUP");
    }

    private String normalize(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    // 🔥 simple similarity (Jaccard-like)
    private double similarity(String a, String b) {
        if (a == null || b == null) return 0;

        int match = 0;
        for (char c : a.toCharArray()) {
            if (b.indexOf(c) >= 0) match++;
        }
        return (double) match / Math.max(a.length(), b.length());
    }
}
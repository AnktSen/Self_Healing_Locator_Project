package healer;

import core.HealingResult;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.openqa.selenium.By;

public class DomSimilarityHealer {

    public HealingResult heal(By by, String dom) {

        Document doc = Jsoup.parse(dom);

        Element best = null;
        int bestScore = 0;

        String target = by.toString().toLowerCase();

        for (Element el : doc.getAllElements()) {

            int score = 0;

            if (!el.id().isEmpty() && target.contains(el.id().toLowerCase())) score += 6;
            if (!el.className().isEmpty() && target.contains(el.className().toLowerCase())) score += 3;
            if (!el.text().isEmpty() && target.contains(el.text().toLowerCase())) score += 2;

            if (score > bestScore) {
                best = el;
                bestScore = score;
            }
        }

        if (best != null) {

            String healed = !best.id().isEmpty()
                    ? "id=" + best.id()
                    : "xpath=//*[text()='" + best.text().trim() + "']";

            return new HealingResult(true, healed, "DOM_SIMILARITY", by.toString(), "DOM");
        }

        return new HealingResult(false, null, null, by.toString(), "DOM");
    }
}
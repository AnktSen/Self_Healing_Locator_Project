package llm.healer;

import com.google.gson.*;
import core.HealingResult;
import okhttp3.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LLMHealer {

    private static final String API_KEY = System.getenv("GROQ_API_KEY");
    private static final String URL = "https://api.groq.com/openai/v1/chat/completions";

    private final WebDriver driver;
    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    public LLMHealer(WebDriver driver) {
        this.driver = driver;
    }

    public HealingResult heal(By by, String dom) {

        try {
            String prompt = buildPrompt(by.toString(), dom);

            String response = call(prompt);
            JsonObject json = parse(response);

            if (json == null) return fail(by);

            String type = json.get("locator_type").getAsString();
            String value = json.get("locator_value").getAsString();

            By healed = buildBy(type, value);

            driver.findElement(healed);

            return new HealingResult(
                    true,
                    healed.toString(),
                    type,
                    by.toString(),
                    "LLM"
            );

        } catch (Exception e) {
            return fail(by);
        }
    }

    private String call(String prompt) throws Exception {

        JsonObject msg = new JsonObject();
        msg.addProperty("role", "user");
        msg.addProperty("content", prompt);

        JsonArray arr = new JsonArray();
        arr.add(msg);

        JsonObject body = new JsonObject();
        body.addProperty("model", "llama3-70b-8192");
        body.add("messages", arr);

        Request request = new Request.Builder()
                .url(URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .post(RequestBody.create(gson.toJson(body),
                        MediaType.parse("application/json")))
                .build();

        Response res = client.newCall(request).execute();
        return res.body().string();
    }

    private JsonObject parse(String raw) {
        try {
            return gson.fromJson(raw, JsonObject.class)
                    .getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsJsonObject();
        } catch (Exception e) {
            return null;
        }
    }

    private By buildBy(String type, String value) {
        switch (type.toLowerCase()) {
            case "id": return By.id(value);
            case "name": return By.name(value);
            case "xpath": return By.xpath(value);
            case "css": return By.cssSelector(value);
            default: return By.xpath(value);
        }
    }

    private String buildPrompt(String locator, String dom) {
        return "Fix this Selenium locator:\n" +
                locator + "\n\nDOM:\n" + dom +
                "\nReturn JSON: locator_type, locator_value";
    }

    private HealingResult fail(By by) {
        return new HealingResult(false, null, null, by.toString(), "LLM");
    }
}
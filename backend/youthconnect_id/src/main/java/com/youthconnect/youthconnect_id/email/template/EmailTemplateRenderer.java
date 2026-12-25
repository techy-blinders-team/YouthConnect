package com.youthconnect.youthconnect_id.email.template;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

/**
 * Fills in the HTML emails stored in {@code resources/templates/email}.
 * A template marks its values as {@code {{name}}}. Values are HTML-escaped,
 * because many of them are typed in by users.
 */
@Component
public class EmailTemplateRenderer {

    private static final String TEMPLATE_FOLDER = "templates/email/";
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{(\\w+)}}");

    private final Map<String, String> templates = new ConcurrentHashMap<>();

    /**
     * @param templateName file name without the .html extension
     * @param values value of every placeholder in the template
     * @throws IllegalArgumentException if the template has a placeholder without a value
     */
    public String render(String templateName, Map<String, ?> values) {
        String template = templates.computeIfAbsent(templateName, this::load);

        return PLACEHOLDER.matcher(template).replaceAll(match -> {
            String name = match.group(1);
            if (!values.containsKey(name)) {
                throw new IllegalArgumentException(
                        "Missing value '" + name + "' for email template '" + templateName + "'");
            }
            return Matcher.quoteReplacement(
                    HtmlUtils.htmlEscape(String.valueOf(values.get(name)), StandardCharsets.UTF_8.name()));
        });
    }

    private String load(String templateName) {
        try {
            return new ClassPathResource(TEMPLATE_FOLDER + templateName + ".html")
                    .getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read email template '" + templateName + "'", e);
        }
    }
}

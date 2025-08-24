package ir.elmando.persianGeyser;

import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

public class TextUtils {
    private static final Map<String, String[]> glyphs = new HashMap<>();
    private static final Set<String> nonConnectors = new HashSet<>();

    static {
        glyphs.put("ا", new String[]{"ا","ﺍ","ﺎ","ﺎ"});
        glyphs.put("آ", new String[]{"آ","ﺁ","ﺂ","ﺂ"});
        glyphs.put("ب", new String[]{"ب","ﺑ","ﺒ","ﺐ"});
        glyphs.put("پ", new String[]{"پ","ﭘ","ﭙ","ﭗ"});
        glyphs.put("ت", new String[]{"ت","ﺗ","ﺘ","ﺖ"});
        glyphs.put("ث", new String[]{"ث","ﺛ","ﺜ","ﺚ"});
        glyphs.put("ج", new String[]{"ج","ﺟ","ﺠ","ﺞ"});
        glyphs.put("چ", new String[]{"چ","ﭼ","ﭽ","ﭻ"});
        glyphs.put("ح", new String[]{"ح","ﺣ","ﺤ","ﺢ"});
        glyphs.put("خ", new String[]{"خ","ﺧ","ﺨ","ﺦ"});
        glyphs.put("د", new String[]{"د","ﺩ","ﺪ","ﺪ"});
        glyphs.put("ذ", new String[]{"ذ","ﺫ","ﺬ","ﺬ"});
        glyphs.put("ر", new String[]{"ر","ﺭ","ﺮ","ﺮ"});
        glyphs.put("ز", new String[]{"ز","ﺯ","ﺰ","ﺰ"});
        glyphs.put("ژ", new String[]{"ژ","ﮊ","ﮋ","ﮋ"});
        glyphs.put("س", new String[]{"س","ﺳ","ﺴ","ﺲ"});
        glyphs.put("ش", new String[]{"ش","ﺷ","ﺸ","ﺶ"});
        glyphs.put("ص", new String[]{"ص","ﺻ","ﺼ","ﺺ"});
        glyphs.put("ض", new String[]{"ض","ﺿ","ﻀ","ﺾ"});
        glyphs.put("ط", new String[]{"ط","ﻃ","ﻄ","ﻂ"});
        glyphs.put("ظ", new String[]{"ظ","ﻇ","ﻈ","ﻆ"});
        glyphs.put("ع", new String[]{"ع","ﻋ","ﻌ","ﻊ"});
        glyphs.put("غ", new String[]{"غ","ﻏ","ﻐ","ﻎ"});
        glyphs.put("ف", new String[]{"ف","ﻓ","ﻔ","ﻒ"});
        glyphs.put("ق", new String[]{"ق","ﻗ","ﻘ","ﻖ"});
        glyphs.put("ک", new String[]{"ک","ﮐ","ﮑ","ﮏ"});
        glyphs.put("گ", new String[]{"گ","ﮔ","ﮕ","ﮓ"});
        glyphs.put("ل", new String[]{"ل","ﻟ","ﻠ","ﻞ"});
        glyphs.put("م", new String[]{"م","ﻣ","ﻤ","ﻢ"});
        glyphs.put("ن", new String[]{"ن","ﻧ","ﻨ","ﻦ"});
        glyphs.put("و", new String[]{"و","ﻭ","ﻮ","ﻮ"});
        glyphs.put("ه", new String[]{"ه","ﻫ","ﻬ","ﻪ"});
        glyphs.put("ی", new String[]{"ی","ﯾ","ﯿ","ﯽ"});

        nonConnectors.addAll(Arrays.asList("ا","آ","د","ذ","ر","ز","ژ","و"));
    }

    // --- Correct shaping (like PHP correctPersianText)
    public static String correctPersianText(String text) {
        List<String> chars = mbStrSplit(text);
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < chars.size(); i++) {
            String curr = chars.get(i);
            String prev = i > 0 ? chars.get(i - 1) : null;
            String next = i < chars.size() - 1 ? chars.get(i + 1) : null;

            // special case for لا ligature
            if ("ل".equals(curr) && "ا".equals(next)) {
                boolean connectsBefore = prev != null && glyphs.containsKey(prev) && !nonConnectors.contains(prev);
                result.append(connectsBefore ? "ﻼ" : "ﻻ");
                i++;
                continue;
            }

            if (!glyphs.containsKey(curr)) {
                result.append(curr);
                continue;
            }

            boolean prevGlyph = prev != null && glyphs.containsKey(prev);
            boolean nextGlyph = next != null && glyphs.containsKey(next);

            boolean connectsBefore = prevGlyph && !nonConnectors.contains(prev);
            boolean connectsAfter = !nonConnectors.contains(curr) && nextGlyph;

            int form = connectsBefore ? (connectsAfter ? 2 : 3) : (connectsAfter ? 1 : 0);
            result.append(glyphs.get(curr)[form]);
        }

        return result.toString();
    }

    // --- Improved RTL text reversal
    public static String reversePersianText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        // Check if text contains Arabic/Persian characters
        Pattern arabicPattern = Pattern.compile("[\\u0600-\\u06FF\\u0750-\\u077F\\uFB50-\\uFDFF\\uFE70-\\uFEFF]");
        if (!arabicPattern.matcher(text).find()) {
            return text;
        }

        // Split text into runs of different character types
        List<TextRun> runs = analyzeTextRuns(text);

        // Process runs according to bidirectional algorithm
        List<TextRun> processedRuns = processBidirectionalRuns(runs);

        // Combine runs back into text
        StringBuilder result = new StringBuilder();
        for (TextRun run : processedRuns) {
            result.append(run.text);
        }

        return result.toString();
    }

    private static class TextRun {
        String text;
        RunType type;

        TextRun(String text, RunType type) {
            this.text = text;
            this.type = type;
        }
    }

    private enum RunType {
        RTL,        // Arabic/Persian text
        LTR,        // Latin text, numbers
        NEUTRAL,    // Spaces, punctuation
        BRACKET_OPEN,
        BRACKET_CLOSE
    }

    private static List<TextRun> analyzeTextRuns(String text) {
        List<TextRun> runs = new ArrayList<>();
        List<String> chars = mbStrSplit(text);

        int i = 0;
        while (i < chars.size()) {
            String ch = chars.get(i);
            RunType type = getCharType(ch);
            StringBuilder run = new StringBuilder(ch);
            i++;

            // Collect consecutive characters of the same type
            while (i < chars.size()) {
                String nextChar = chars.get(i);
                RunType nextType = getCharType(nextChar);

                // Special handling for brackets
                if (type == RunType.BRACKET_OPEN || type == RunType.BRACKET_CLOSE) {
                    break;
                }
                if (nextType == RunType.BRACKET_OPEN || nextType == RunType.BRACKET_CLOSE) {
                    break;
                }

                if (type == nextType ||
                        (type == RunType.NEUTRAL && nextType == RunType.RTL) ||
                        (type == RunType.RTL && nextType == RunType.NEUTRAL)) {
                    run.append(nextChar);
                    if (nextType != RunType.NEUTRAL) {
                        type = nextType; // Update type if we absorbed RTL/LTR
                    }
                    i++;
                } else {
                    break;
                }
            }

            runs.add(new TextRun(run.toString(), type));
        }

        return runs;
    }

    private static RunType getCharType(String ch) {
        if (ch.matches("[\\u0600-\\u06FF\\u0750-\\u077F\\uFB50-\\uFDFF\\uFE70-\\uFEFF]")) {
            return RunType.RTL;
        } else if (ch.matches("[A-Za-z0-9]")) {
            return RunType.LTR;
        } else if (ch.matches("[({\\[<]")) {
            return RunType.BRACKET_OPEN;
        } else if (ch.matches("[)}\\]>]")) {
            return RunType.BRACKET_CLOSE;
        } else {
            return RunType.NEUTRAL;
        }
    }

    private static List<TextRun> processBidirectionalRuns(List<TextRun> runs) {
        List<TextRun> result = new ArrayList<>();
        List<TextRun> rtlGroup = new ArrayList<>();

        for (int i = 0; i < runs.size(); i++) {
            TextRun run = runs.get(i);

            if (run.type == RunType.RTL ||
                    (run.type == RunType.NEUTRAL && !rtlGroup.isEmpty())) {
                rtlGroup.add(run);
            } else {
                // Process accumulated RTL group
                if (!rtlGroup.isEmpty()) {
                    result.addAll(processRTLGroup(rtlGroup));
                    rtlGroup.clear();
                }

                // Handle brackets specially
                if (run.type == RunType.BRACKET_OPEN) {
                    result.add(new TextRun(flipBracket(run.text), RunType.BRACKET_CLOSE));
                } else if (run.type == RunType.BRACKET_CLOSE) {
                    result.add(new TextRun(flipBracket(run.text), RunType.BRACKET_OPEN));
                } else {
                    result.add(run);
                }
            }
        }

        // Process any remaining RTL group
        if (!rtlGroup.isEmpty()) {
            result.addAll(processRTLGroup(rtlGroup));
        }

        return result;
    }

    private static List<TextRun> processRTLGroup(List<TextRun> rtlGroup) {
        List<TextRun> result = new ArrayList<>();

        // Reverse the order of runs in the RTL group
        Collections.reverse(rtlGroup);

        for (TextRun run : rtlGroup) {
            if (run.type == RunType.RTL) {
                // Reverse the characters within RTL runs
                List<String> chars = mbStrSplit(run.text);
                Collections.reverse(chars);
                result.add(new TextRun(String.join("", chars), run.type));
            } else {
                // Keep neutral characters as-is (spaces, punctuation)
                result.add(run);
            }
        }

        return result;
    }

    private static String flipBracket(String bracket) {
        switch (bracket) {
            case "(": return ")";
            case ")": return "(";
            case "[": return "]";
            case "]": return "[";
            case "{": return "}";
            case "}": return "{";
            case "<": return ">";
            case ">": return "<";
            default: return bracket;
        }
    }

    // --- Unicode-safe split (like mb_str_split)
    public static List<String> mbStrSplit(String text) {
        return text.codePoints()
                .mapToObj(cp -> new String(Character.toChars(cp)))
                .collect(Collectors.toList());
    }

    // --- Full processing (like PHP process)
    public static String process(String text) {
        return reversePersianText(correctPersianText(text));
    }

    // alias for chat
    public static String makeRTL(String text) {
        return process(text);
    }
}
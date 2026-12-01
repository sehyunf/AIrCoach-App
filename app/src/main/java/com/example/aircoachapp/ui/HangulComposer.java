package com.example.aircoachapp.ui;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.BaseInputConnection;
import android.widget.EditText;

/**
 * Windows 물리 키보드 + Android 에뮬레이터 환경 등에서 한글 입력 시
 * 호환 자모(예: "ㅈㅣㅂ")로 분리되어 들어오는 현상을 완성형 한글("집")로 조합하는 유틸.
 *
 * - 소프트 키보드(Gboard, 삼성 키보드 등)가 IME 조합(Composing Span) 중일 때는 개입하지 않습니다.
 * - 삭제(Backspace) 시에는 재조합을 수행하지 않습니다.
 */
public final class HangulComposer {

    private static final int HANGUL_BASE = 0xAC00;
    private static final int HANGUL_END = 0xD7A3;
    private static final int CHOSUNG_COUNT = 19;
    private static final int JUNGSUNG_COUNT = 21;
    private static final int JONGSUNG_COUNT = 28;

    private static final char[] CHOSUNG = {
            'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ',
            'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    };

    private static final char[] JUNGSUNG = {
            'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ', 'ㅙ',
            'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ'
    };

    private static final char[] JONGSUNG = {
            '\0', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ', 'ㄺ', 'ㄻ', 'ㄼ', 'ㄽ', 'ㄾ',
            'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ', 'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    };

    private HangulComposer() {
    }

    /**
     * EditText에 한글 자모 자동 조합 TextWatcher를 부착합니다.
     */
    public static void attach(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            private boolean selfChange = false;
            private boolean isDeleting = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if (!selfChange) {
                    isDeleting = count > 0 && after == 0;
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // no-op
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (selfChange || isDeleting || s == null || s.length() < 2) {
                    return;
                }
                // 소프트 키보드 IME가 조합 중인 경우 개입하지 않음
                if (BaseInputConnection.getComposingSpanStart(s) != -1) {
                    return;
                }

                String original = s.toString();
                int selEnd = editText.getSelectionEnd();
                if (selEnd < 0 || selEnd > original.length()) {
                    selEnd = original.length();
                }

                String prefix = original.substring(0, selEnd);
                String composedPrefix = compose(prefix);
                if (composedPrefix.equals(prefix)) {
                    return;
                }

                String result = composedPrefix + original.substring(selEnd);
                selfChange = true;
                try {
                    s.replace(0, s.length(), result);
                    int nextCursor = Math.min(composedPrefix.length(), s.length());
                    editText.setSelection(nextCursor);
                } finally {
                    selfChange = false;
                }
            }
        });
    }

    /**
     * 문자열 내 분리된 한글 호환 자모(ㅈㅣㅂ 등)를 표준 두벌식 규칙에 따라 완성형 한글(집)로 조합합니다.
     */
    public static String compose(String input) {
        if (input == null || input.length() < 2) {
            return input == null ? "" : input;
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            appendChar(sb, input.charAt(i));
        }
        return sb.toString();
    }

    /**
     * 초성 검색을 위해 완성형 한글에서 초성을 추출합니다. (예: "종로구" -> "ㅈㄹㄱ")
     */
    public static String extractChosung(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (isHangulSyllable(ch)) {
                int cho = (ch - HANGUL_BASE) / (JUNGSUNG_COUNT * JONGSUNG_COUNT);
                sb.append(CHOSUNG[cho]);
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    public static boolean isHangulSyllable(char ch) {
        return ch >= HANGUL_BASE && ch <= HANGUL_END;
    }

    public static boolean isCompatibilityJamo(char ch) {
        return ch >= 0x3131 && ch <= 0x3163;
    }

    public static boolean isConsonant(char ch) {
        return ch >= 0x3131 && ch <= 0x314E;
    }

    public static boolean isVowel(char ch) {
        return ch >= 0x314F && ch <= 0x3163;
    }

    private static void appendChar(StringBuilder sb, char ch) {
        if (sb.length() == 0) {
            sb.append(ch);
            return;
        }
        int lastIdx = sb.length() - 1;
        char prev = sb.charAt(lastIdx);

        if (isConsonant(ch)) {
            if (isHangulSyllable(prev)) {
                int code = prev - HANGUL_BASE;
                int cho = code / (JUNGSUNG_COUNT * JONGSUNG_COUNT);
                int jung = (code % (JUNGSUNG_COUNT * JONGSUNG_COUNT)) / JONGSUNG_COUNT;
                int jong = code % JONGSUNG_COUNT;

                if (jong == 0) {
                    int newJong = indexOfJong(ch);
                    if (newJong > 0) {
                        sb.setCharAt(lastIdx, buildSyllable(cho, jung, newJong));
                        return;
                    }
                } else {
                    int combinedJong = combineJong(jong, ch);
                    if (combinedJong > 0) {
                        sb.setCharAt(lastIdx, buildSyllable(cho, jung, combinedJong));
                        return;
                    }
                }
            }
            sb.append(ch);
            return;
        }

        if (isVowel(ch)) {
            int jungIdx = indexOfJung(ch);
            if (jungIdx < 0) {
                sb.append(ch);
                return;
            }

            if (isConsonant(prev)) {
                int choIdx = indexOfCho(prev);
                if (choIdx >= 0) {
                    sb.setCharAt(lastIdx, buildSyllable(choIdx, jungIdx, 0));
                    return;
                }
            } else if (isVowel(prev)) {
                int prevJung = indexOfJung(prev);
                int combinedJung = combineJung(prevJung, jungIdx);
                if (combinedJung >= 0) {
                    sb.setCharAt(lastIdx, JUNGSUNG[combinedJung]);
                    return;
                }
            } else if (isHangulSyllable(prev)) {
                int code = prev - HANGUL_BASE;
                int cho = code / (JUNGSUNG_COUNT * JONGSUNG_COUNT);
                int jung = (code % (JUNGSUNG_COUNT * JONGSUNG_COUNT)) / JONGSUNG_COUNT;
                int jong = code % JONGSUNG_COUNT;

                if (jong == 0) {
                    int combinedJung = combineJung(jung, jungIdx);
                    if (combinedJung >= 0) {
                        sb.setCharAt(lastIdx, buildSyllable(cho, combinedJung, 0));
                        return;
                    }
                } else {
                    // 도깨비불 현상: 종성을 다음 글자의 초성으로 분리
                    int[] split = splitCompoundJong(jong);
                    if (split != null) {
                        int nextCho = indexOfCho(JONGSUNG[split[1]]);
                        if (nextCho >= 0) {
                            sb.setCharAt(lastIdx, buildSyllable(cho, jung, split[0]));
                            sb.append(buildSyllable(nextCho, jungIdx, 0));
                            return;
                        }
                    } else {
                        int nextCho = indexOfCho(JONGSUNG[jong]);
                        if (nextCho >= 0) {
                            sb.setCharAt(lastIdx, buildSyllable(cho, jung, 0));
                            sb.append(buildSyllable(nextCho, jungIdx, 0));
                            return;
                        }
                    }
                }
            }
            sb.append(ch);
            return;
        }

        sb.append(ch);
    }

    private static char buildSyllable(int cho, int jung, int jong) {
        return (char) (HANGUL_BASE + (cho * JUNGSUNG_COUNT * JONGSUNG_COUNT) + (jung * JONGSUNG_COUNT) + jong);
    }

    private static int indexOfCho(char ch) {
        for (int i = 0; i < CHOSUNG_COUNT; i++) {
            if (CHOSUNG[i] == ch) {
                return i;
            }
        }
        return -1;
    }

    private static int indexOfJung(char ch) {
        for (int i = 0; i < JUNGSUNG_COUNT; i++) {
            if (JUNGSUNG[i] == ch) {
                return i;
            }
        }
        return -1;
    }

    private static int indexOfJong(char ch) {
        for (int i = 1; i < JONGSUNG_COUNT; i++) {
            if (JONGSUNG[i] == ch) {
                return i;
            }
        }
        return -1;
    }

    private static int combineJung(int firstJung, int secondJung) {
        char a = JUNGSUNG[firstJung];
        char b = JUNGSUNG[secondJung];
        if (a == 'ㅗ') {
            if (b == 'ㅏ') return indexOfJung('ㅘ');
            if (b == 'ㅐ') return indexOfJung('ㅙ');
            if (b == 'ㅣ') return indexOfJung('ㅚ');
        } else if (a == 'ㅜ') {
            if (b == 'ㅓ') return indexOfJung('ㅝ');
            if (b == 'ㅔ') return indexOfJung('ㅞ');
            if (b == 'ㅣ') return indexOfJung('ㅟ');
        } else if (a == 'ㅡ') {
            if (b == 'ㅣ') return indexOfJung('ㅢ');
        }
        return -1;
    }

    private static int combineJong(int firstJongIdx, char secondConsonant) {
        char a = JONGSUNG[firstJongIdx];
        if (a == 'ㄱ' && secondConsonant == 'ㅅ') return indexOfJong('ㄳ');
        if (a == 'ㄴ' && secondConsonant == 'ㅈ') return indexOfJong('ㄵ');
        if (a == 'ㄴ' && secondConsonant == 'ㅎ') return indexOfJong('ㄶ');
        if (a == 'ㄹ') {
            if (secondConsonant == 'ㄱ') return indexOfJong('ㄺ');
            if (secondConsonant == 'ㅁ') return indexOfJong('ㄻ');
            if (secondConsonant == 'ㅂ') return indexOfJong('ㄼ');
            if (secondConsonant == 'ㅅ') return indexOfJong('ㄽ');
            if (secondConsonant == 'ㅌ') return indexOfJong('ㄾ');
            if (secondConsonant == 'ㅍ') return indexOfJong('ㄿ');
            if (secondConsonant == 'ㅎ') return indexOfJong('ㅀ');
        }
        if (a == 'ㅂ' && secondConsonant == 'ㅅ') return indexOfJong('ㅄ');
        return -1;
    }

    private static int[] splitCompoundJong(int jongIdx) {
        char ch = JONGSUNG[jongIdx];
        switch (ch) {
            case 'ㄳ': return new int[]{indexOfJong('ㄱ'), indexOfJong('ㅅ')};
            case 'ㄵ': return new int[]{indexOfJong('ㄴ'), indexOfJong('ㅈ')};
            case 'ㄶ': return new int[]{indexOfJong('ㄴ'), indexOfJong('ㅎ')};
            case 'ㄺ': return new int[]{indexOfJong('ㄹ'), indexOfJong('ㄱ')};
            case 'ㄻ': return new int[]{indexOfJong('ㄹ'), indexOfJong('ㅁ')};
            case 'ㄼ': return new int[]{indexOfJong('ㄹ'), indexOfJong('ㅂ')};
            case 'ㄽ': return new int[]{indexOfJong('ㄹ'), indexOfJong('ㅅ')};
            case 'ㄾ': return new int[]{indexOfJong('ㄹ'), indexOfJong('ㅌ')};
            case 'ㄿ': return new int[]{indexOfJong('ㄹ'), indexOfJong('ㅍ')};
            case 'ㅀ': return new int[]{indexOfJong('ㄹ'), indexOfJong('ㅎ')};
            case 'ㅄ': return new int[]{indexOfJong('ㅂ'), indexOfJong('ㅅ')};
            default: return null;
        }
    }
}

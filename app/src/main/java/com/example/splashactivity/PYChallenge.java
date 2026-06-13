package com.example.splashactivity;

public class PYChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"ぴゃ", "ぴゅ", "ぴょ"};
    }

    @Override
    protected String getCategoryName() {
        return "PY";
    }

    @Override
    protected int getBackgroundResource() {
        return R.drawable.yoon_castle;
    }

    @Override
    protected int getMonsterDrawable() {
        return R.drawable.golem;
    }

    @Override
    protected void playCharacterSound(String character) {
        switch (character) {
            case "ぴゃ": playSound(R.raw.pya_hira); break;
            case "ぴゅ": playSound(R.raw.pyu_hira); break;
            case "ぴょ": playSound(R.raw.pyo_hira); break;
        }
    }
}

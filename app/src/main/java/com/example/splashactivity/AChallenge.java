package com.example.splashactivity;

public class AChallenge extends BaseChallengeActivity {

    @Override
    protected String[] getCharacters() {
        return new String[]{"あ", "い", "う", "え", "お"};
    }

    @Override
    protected String getCategoryName() {
        return "A";
    }

    @Override
    protected int getBackgroundResource() {
        return R.drawable.seion_castle;
    }

    @Override
    protected int getMonsterDrawable() {
        return R.drawable.goblin;
    }

    @Override
    protected void playCharacterSound(String character) {
        switch (character) {
            case "あ": playSound(R.raw.a_hira); break;
            case "い": playSound(R.raw.i_hira); break;
            case "う": playSound(R.raw.u_hira); break;
            case "え": playSound(R.raw.e_hira); break;
            case "お": playSound(R.raw.o_hira); break;
        }
    }
}

package com.jetteam.daisylibrary.player.classes;


/***/
public class LKFFragment {
    /* Constants */
    private static final String LogTag = "LogTagLKFFragment";
    private static final String EXT_LKF = ".lkf";
    private static final String EXT_MP3 = ".mp3";
    private static final String FRAGMENT_MASK = "####" + EXT_LKF;

    /* Variables */
    private String srcPath, destPath;

    /** Constructor */
    public LKFFragment(String srcPath) {
        this.srcPath = srcPath;
    }
}

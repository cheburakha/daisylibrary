package com.jetteam.daisylibrary.player.classes;


import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;


/***/
public class LGKBook {
    /* Constants */
    private static final String LogTag = "LogTagLGKBook";
    private static final String EXT_LGK = ".lgk";
    private static final String BOOK_MASK = "BOOK_###" + EXT_LGK;

    /* Variables */
    private String name;
    private String id;
    private String playListPath;
    private LinkedHashMap<Integer, LKFFragment> fragments;
    private List<String> comments;

    /** Constructor */
    public LGKBook(String playListPath) {
        this.playListPath = playListPath;
        this.fragments = new LinkedHashMap<>();
        this.comments = new ArrayList<>();

        this.parsePlaylist();
    }

    private void parsePlaylist() {
        // this.name = "TestBook1";
        // this.fragments.put(0, new LKFFragment(BOOKS_ROOT_DIR + "/BOOK_001/0001.lkf"));
    }
}

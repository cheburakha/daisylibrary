package com.jetteam.daisylibrary.player;


import com.jetteam.daisylibrary.LoggerInterface;
import com.jetteam.daisy.player.LKFDecoder;

import java.io.*;


/***/
public class Player {
    /* Variables */
    private LoggerInterface logger;

    /** Constructor */
    public Player() {}

    public LoggerInterface getLogger() { return logger; }
    public void setLogger(LoggerInterface logger) { this.logger = logger; }

    /***/
    public void blindlullaby() {}

    /***/
    private void decoder() {}

    /***/
    public File decodeFile(String srcPath) {
        File srcFile = new File(srcPath);
        File destFile = null;
        if ( srcFile.exists() && !srcFile.isDirectory() ) {
            int lkfExtStart = srcPath.toLowerCase().indexOf(".lkf");
            if ( lkfExtStart != -1 ) {
                logger.infoLog("decode, src path is an lkf: " + srcPath);
                String destPath = srcPath.substring(0, lkfExtStart) + ".mp3";
                logger.infoLog("decode, dest path is: " + destPath);
                destFile = new File(destPath);
                if ( !destFile.exists() ) {
                    InputStream fileInputStream = null;
                    FileOutputStream fileOutputStream = null;
                    byte[] srcBytes = new byte[512], destBytes = new byte[512];
                    try {
                        logger.infoLog("decode, starting decoding ...");
                        fileInputStream = new FileInputStream(srcFile);
                        fileOutputStream = new FileOutputStream(destFile);
                        int read = -1;
                        while ( (read = fileInputStream.read(srcBytes, 0, srcBytes.length) ) > 0 ) {
                            LKFDecoder decoder = new LKFDecoder(srcBytes, destBytes);
                            decoder.decode();
                            fileOutputStream.write(destBytes, 0, read);
                        }
                        logger.infoLog("decode, decoding end");
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        if (fileInputStream != null) try { fileInputStream.close(); } catch (IOException ise) {
                            ise.printStackTrace();
                        }
                        if (fileOutputStream != null) try { fileOutputStream.close(); } catch (IOException ose) {
                            ose.printStackTrace();
                        }
                    }
                } else {
                    logger.infoLog("decode, dest path already exists");
                }
            } else {
                logger.failLog("decode, src path is not an lkf file: " + srcPath);
            }
        } else {
            logger.failLog("decode, incorrect src path: " + srcPath);
        }
        return destFile;
    }

    /***/
    public void togglePlaying() {
    }
}

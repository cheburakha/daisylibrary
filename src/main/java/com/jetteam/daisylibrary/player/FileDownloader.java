package com.jetteam.daisylibrary.player;


import com.jetteam.daisylibrary.LoggerInterface;
import com.jetteam.daisylibrary.daisyonline.SOAPPatterns;
import org.apache.commons.io.FilenameUtils;

import java.io.*;
import java.net.URL;
import java.util.regex.Matcher;


/***/
public class FileDownloader implements Runnable {
    /* Variables */
    private String assetsPath;
    private LoggerInterface logger;

    /***/
    public FileDownloader() {
    }

    @Override
    public void run() {}

    public String getAssetsPath() { return assetsPath; }
    public void setAssetsPath(String assetsPath) { this.assetsPath = assetsPath; }

    public LoggerInterface getLogger() { return logger; }
    public void setLogger(LoggerInterface logger) { this.logger = logger; }

    /***/
    public File resolveAssetsFolder() {
        File assetsDir = null;
        if ( this.getAssetsPath() != null && this.getAssetsPath().length() > 0 ) {
            assetsDir = new File(this.assetsPath);
            if ( !assetsDir.exists() ) {
                if ( !assetsDir.mkdirs() ) {
                    logger.failLog("resolveAssetsDir, error creating assets path");
                    return null;
                }
            }
            if ( !assetsDir.isDirectory() ) {
                logger.failLog("resolveAssetsDir, assets path is not directory");
                return null;
            }
        }
        return assetsDir;
    }

    /***/
    public File resolveBookFolder(File assetsFolder, String url) {
        Matcher folderMatcher = SOAPPatterns.BOOKFOLDER.matcher(url);
        if ( assetsFolder != null && folderMatcher.find() ) {
            String folderName = folderMatcher.group(1);
            String booksFolderName = folderMatcher.group(2);
            logger.infoLog("got resolved folders: " + folderName + " / " + booksFolderName);
            File bookDir = new File(assetsFolder, folderName);
            if ( !bookDir.exists() ) {
                if ( !bookDir.mkdirs() ) {
                    logger.failLog("resolveBookFolder, error creating book path");
                    return null;
                }
            }
            if ( !bookDir.isDirectory() ) {
                logger.failLog("resolveBookFolder, book path is not directory");
                return null;
            }
            return bookDir;
        } else {
            logger.failLog("resolveBookFolder, blank assets / url");
            return null;
        }
    }

    /***/
    public static String resolveFileName(String url) {
        return FilenameUtils.getName(url);
    }

    /***/
    public File resolveMediaFile(String url) {
        File assetsFolder = resolveAssetsFolder();
        File bookFolder = resolveBookFolder(assetsFolder, url);
        String fileName = resolveFileName(url);
        File mediaFile = null;
        if ( assetsFolder == null ) logger.failLog("resolveMediaFile, assets folder is null");
        else if ( bookFolder == null ) logger.failLog("resolveMediaFile, book folder is null");
        else if ( fileName == null || fileName.length() == 0 ) logger.failLog("resolveMediaFile, fileName is null");
        else mediaFile = new File(bookFolder, resolveFileName(url));
        return mediaFile;
    }

    /***/
    public File downloadFile(String url, String destPath) {
        FileOutputStream fos = null;
        BufferedInputStream in = null;
        File downloaded = null;
        try {
            logger.infoLog("download, starting from url: " + url);
            fos = new FileOutputStream(destPath);
            byte[] data = new byte[512];
            int count;
            in = new BufferedInputStream( new URL(url).openStream() );
            while((count = in.read(data,0,512)) != -1) fos.write(data, 0, count);
            // Finished
            downloaded = new File(destPath);
            logger.infoLog("download, finished file: " + destPath);
        } catch (Exception gene) {
            gene.printStackTrace();
            logger.failLog("download, got exception");
        } finally {
            if (fos != null) try { fos.close(); } catch (IOException oute) {
                oute.printStackTrace();
            }
            if (in != null) try { in.close(); } catch (IOException ine) {
                ine.printStackTrace();
            }
        }
        return downloaded;
    }
}

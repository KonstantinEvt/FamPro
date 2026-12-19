package ru.memman.holders;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Getter
@Log4j2
public class TextHolderBy implements AbstractTextHolder {
    @Value("${application.text.by}")
    private String textPath;
    @Value("${application.storageAll}")
    private String mainPath;
    private Map<Integer, String> globalMenu;
    private Map<String, String> langMatrix;
    private Map<Integer, String> localMenu;
    private Map<Integer, String> globalTexts;

    @PostConstruct
    @Override
    public void loadGlobalMenu() {
        try {
            globalMenu = loadNumberedContent(mainPath.concat(textPath.concat("/globalMenu.txt")));
            log.info("loading GlobalMenu (Belarusian) is done");
       } catch (RuntimeException e) {
            globalMenu = new ConcurrentHashMap<>();
            langMatrix=new ConcurrentHashMap<>();
            log.warn("loading GlobalMenu (Belarusian) not happened - map of GlobalMenu is Empty");
        }

    }

    @PostConstruct
    @Override
    public void loadLocalMenu() {
        try {
            localMenu = loadNumberedContent(mainPath.concat(textPath.concat("/localMenu.txt")));
            log.info("loading localeMenu (Belarusian) is done");
        } catch (RuntimeException e) {
            localMenu = new ConcurrentHashMap<>();
            log.warn("loading localeMenu (Belarusian) not happened - map of localeMenu is Empty");
        }
    }

    @PostConstruct
    @Override
    public void loadGlobalTexts() {
        try {
            globalTexts = loadNumberedContent(mainPath.concat(textPath.concat("/globalTexts.txt")));
            log.info("loading globalTexts (Belarusian) is done");
        } catch (RuntimeException e) {
            globalTexts = new ConcurrentHashMap<>();
            log.warn("loading globalTexts (Belarusian) not happened - map of globalTexts is Empty");
        }
    }
    @PostConstruct
    @Override
    public void loadLangMatrix() {
        try {
            langMatrix = loadStringContent(mainPath.concat(textPath.concat("/langMatrix.txt")));
            log.info("loading langMatrix (Belarusian) is done");
        } catch (RuntimeException e) {
            globalTexts=new ConcurrentHashMap<>();
            log.warn("loading langMatrix (Belarusian) not happened - map of langMatrix is Empty");
        }
    }
}
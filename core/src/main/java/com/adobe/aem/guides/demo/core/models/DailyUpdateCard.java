package com.adobe.aem.guides.demo.core.models;

public class DailyUpdateCard {

    private final String title;
    private final String description;
    private final String image;
    private final String category;
    private final String publishDate;
    private final String cardLink;

    public DailyUpdateCard(String title, String description,
            String image, String category, String publishDate,
            String cardLink) {

        this.title = title;
        this.description = description;
        this.image = image;
        this.category = category;
        this.publishDate = publishDate;
        this.cardLink = cardLink;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }

    public String getCategory() {
        return category;
    }

    public String getPublishDate() {
        return publishDate;
    }

    public String getCardLink() {
        return cardLink;
    }
}
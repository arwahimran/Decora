package com.example.decora;

public class Design {
    public long id;
    public String userEmail, title, prompt, style, originalUri, resultUri;
    public boolean favorite;
    public long createdAt;

    public Design() { }

    public Design(String userEmail, String title, String prompt, String style,
                  String originalUri, String resultUri) {
        this.userEmail = userEmail;
        this.title = title;
        this.prompt = prompt;
        this.style = style;
        this.originalUri = originalUri;
        this.resultUri = resultUri;
        this.createdAt = System.currentTimeMillis();
    }
}
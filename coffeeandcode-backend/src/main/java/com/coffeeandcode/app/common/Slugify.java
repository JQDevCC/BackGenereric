package com.coffeeandcode.app.common;

public class Slugify {
    public static String slug(String input) {
        if (input == null) return null;
        String s = input.toLowerCase().trim()
                .replaceAll("[áàäâ]","a").replaceAll("[éèëê]","e")
                .replaceAll("[íìïî]","i").replaceAll("[óòöô]","o")
                .replaceAll("[úùüû]","u").replaceAll("ñ","n")
                .replaceAll("[^a-z0-9]+","-")
                .replaceAll("(^-|-$)","");
        return s;
    }
}

package com.herbruns.newrecruits.util.discord;

public class Discord {
    public static Embed createEmbeddedMessage(String msg, String recruiter_name, String invited_name) {
        Author author = new Author();
        author.setName(recruiter_name);

        Embed embed = new Embed();
        embed.setAuthor(author);
        Field recruiter = new Field();
        recruiter.setName("Recruiter");
        recruiter.setValue(recruiter_name);
        recruiter.setInline(false);
        Field invited = new Field();
        invited.setName("Invited/Joined");
        invited.setValue(invited_name);
        invited.setInline(false);

        embed.setFields(new Field[]{recruiter, invited});
        embed.setDescription(msg);
        return embed;
    }
}

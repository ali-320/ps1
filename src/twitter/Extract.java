/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extract consists of methods that extract information from a list of tweets.
 * 
 * DO NOT change the method signatures and specifications of these methods, but
 * you should implement their method bodies, and you may add new public or
 * private methods or classes if you like.
 */
public class Extract {

    /**
     * Get the time period spanned by tweets.
     * 
     * @param tweets
     *            list of tweets with distinct ids, not modified by this method.
     * @return a minimum-length time interval that contains the timestamp of
     *         every tweet in the list.
     * @throws IllegalArgumentException if the list is empty
     */
	public static Timespan getTimespan(List<Tweet> tweets) {
	    //Check for empty list
		if (tweets.isEmpty()) {
	        throw new IllegalArgumentException("Tweet list must not be empty");
	    }
	    //Initialize min and max to the timestamp of the first tweet.
		Instant min = tweets.get(0).getTimestamp();
	    Instant max = tweets.get(0).getTimestamp();
	    //Iterate through tweets to find earliest and latest timestamps
	    for (Tweet tweet : tweets) {
	        Instant timestamp = tweet.getTimestamp();
	        if (timestamp.isBefore(min)) {
	            min = timestamp;
	        }
	        if (timestamp.isAfter(max)) {
	            max = timestamp;
	        }
	    }
	    //Return a timespan covering the min and max timestamps
	    return new Timespan(min, max);
	}


    /**
     * Get usernames mentioned in a list of tweets.
     * 
     * @param tweets
     *            list of tweets with distinct ids, not modified by this method.
     * @return the set of usernames who are mentioned in the text of the tweets.
     *         A username-mention is "@" followed by a Twitter username (as
     *         defined by Tweet.getAuthor()'s spec).
     *         The username-mention cannot be immediately preceded or followed by any
     *         character valid in a Twitter username.
     *         For this reason, an email address like bitdiddle@mit.edu does NOT 
     *         contain a mention of the username mit.
     *         Twitter usernames are case-insensitive, and the returned set may
     *         include a username at most once.
     */
	public static Set<String> getMentionedUsers(List<Tweet> tweets)
	{
		//set to store mentioned users, while using lower case
		Set<String> mentionedUsers = new HashSet<>();
		
		//Regular expression:
		// (?<![A-Za-z0-9_-]) ensures that @ is not preceded by a valid username  character
		// @([A-Za-z0-9_-]+) matches @ followed by one or more valid username characters 
		// (?![A-Za-z0-9_-]) ensures username is not immediately followed by a valid username character.
		Pattern mentionPattern = Pattern.compile("(?<![A-Za-z0-9_-])@([A-Za-z0-9_-]+)(?![A-Za-z0-9_-])");
		
		for (Tweet tweet : tweets) {
			Matcher matcher = mentionPattern.matcher(tweet.getText());
			while (matcher.find()) {
				//Add the mentioned username in the result
				mentionedUsers.add(matcher.group(1).toLowerCase());
			}
		}
		
		return mentionedUsers;
	}

}

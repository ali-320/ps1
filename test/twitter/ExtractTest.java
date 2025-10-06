/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public class ExtractTest {

    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     */
    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");
    
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "Charlie", "lunch time!", d3);
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testGetTimespanEmptyList() {
    	//Test Partition: Testing an empty list
    	Extract.getTimespan(Collections.emptyList());
    }
    
    @Test
    public void testGetTimespanOneTweet() {
    	//Test partition: single tweet, start and end should be the same
    	Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1));
    	assertEquals("expected start", d1, timespan.getStart());
    	assertEquals("expected end", d1, timespan.getEnd());
    }
    
    @Test
    public void testGetTimespanTwoTweets() {
    	//Test partition: two tweets, start and end should match their time stamps
    	Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
    	assertEquals("expected start", d1, timespan.getStart());
    	assertEquals("expected end", d2, timespan.getEnd());
    }
    
    @Test
    public void testGetTimespanAllSameTimestamp() {
    	//Test partition: all tweets have same timestamp
    	Tweet t1 = new Tweet(4, "user", "msg", d1);
    	Tweet t2 = new Tweet(5, "user", "msg", d1);
    	Timespan timespan = Extract.getTimespan(Arrays.asList(t1, t2));
    	assertEquals("expected start", d1, timespan.getStart());
    	assertEquals("expected end", d1, timespan.getEnd());
    }
    
    @Test
    public void testGetTimespanIncreasingTimestamp() {
    	//Test partition: tweets in increasing order of timestamp
    	Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2, tweet3));
    	assertEquals("expected start", d1, timespan.getStart());
    	assertEquals("expected end", d3, timespan.getEnd());
    }
    
    @Test
    public void testGetTimespanDecreasingTimestamp() {
    	//Test partition: tweets in decreasing order of timestamp
    	Timespan timespan = Extract.getTimespan(Arrays.asList(tweet3, tweet2, tweet1));
    	assertEquals("expected start", d1, timespan.getStart());
    	assertEquals("expected end", d3, timespan.getEnd());
    }
    
    @Test
    public void testGetTimespanRandomOrder() {
    	//Test partition: tweets in random order of timestamp
    	Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet3, tweet1));
    	assertEquals("expected start", d1, timespan.getStart());
    	assertEquals("expected end", d3, timespan.getEnd());
    }
    
    @Test
    public void testGetMentionedUsersNoMention() {
        //No "@" present expect empty set
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet1));
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }
    
    @Test
    public void testGetMentionedUsersEmptyList() {
        //Partition: List is empty, and it should return empty set
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Collections.emptyList());
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }

    @Test
    public void testGetMentionedUsersSingleMentionStart() {
        //Mention appears at the start of the tweet
    	Tweet t = new Tweet(6, "foo", "@alice hi there!", d1);
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t));
        assertEquals(Set.of("alice"), mentionedUsers);
        
    }
    
    @Test
    public void testGetMentionedUsersSingleMentionEnd() {
        //Mention appears at the start of the tweet
    	Tweet t = new Tweet(7, "foo", "hi there! @alice", d2);
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t));
        assertEquals(Set.of("alice"), mentionedUsers);
        
    }
    
    @Test
    public void testGetMentionedUsersInvalidMention() {
        //Mention in email should not be matched
    	Tweet t = new Tweet(8, "foo", "email from bob@mit.edu", d1);
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t));
        assertTrue(mentionedUsers.isEmpty());
    }
    
    @Test
    public void testGetMentionedUsersWithPunctuation() {
        //Mention surrounded by space and punctuation, but is valid
    	Tweet t = new Tweet(9, "foo", "hello, @charlie! How it's going?", d1);
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t));
        assertEquals(Set.of("charlie"), mentionedUsers);
    }
    
    @Test
    public void testGetMentionedUsersWithMixedCase() {
        //Mentions should be case insensitive and should appear once in set
    	Tweet t = new Tweet(10, "foo", "Thanks @DaVe and @dave for coming!", d2);
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t));
        assertEquals(Set.of("dave"), mentionedUsers);
    }
    
    @Test
    public void testGetMentionedUsersMultipleMentions() {
        //Multiple valid mentions in a tweet
    	Tweet t = new Tweet(11, "foo", "Enjoying with @eve, @frank, and @gary.", d1);
    	Set<String> expected = new HashSet<>(Arrays.asList("eve", "frank", "gary"));
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t));
        assertEquals(expected, mentionedUsers);
    }
    
    @Test
    public void testGetMentionedUsersAcrossTweets() {
        //Mentions spread across multiple tweets
    	Tweet t4 = new Tweet(12, "foo", "hi @alice", d1);
    	Tweet t5 = new Tweet(13, "bar", "yo @bob", d2);
    	Set<String> expected = new HashSet<>(Arrays.asList("alice", "bob"));
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t4, t5));
        assertEquals(expected, mentionedUsers);
    }
    
    @Test
    public void testGetMentionedUsersAdjacenUsernames() {
        //Mentions directly attached to valid username characters should not match
    	Tweet t = new Tweet(14, "foo", "abc@john xyz@john123z @john123", d1);
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t));
        assertEquals(Set.of("john123"), mentionedUsers);
    }
    
    @Test
    public void testGetMentionedUsersRepeated() {
        //Same mention multiple times
    	Tweet t = new Tweet(15, "foo", "@ralph let's meet with @ralph", d1);
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t));
        assertEquals(Set.of("ralph"), mentionedUsers);
    }
    
    
    /*
     * Warning: all the tests you write here must be runnable against any
     * Extract class that follows the spec. It will be run against several staff
     * implementations of Extract, which will be done by overwriting
     * (temporarily) your version of Extract with the staff's version.
     * DO NOT strengthen the spec of Extract or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in Extract, because that means you're testing a
     * stronger spec than Extract says. If you need such helper methods, define
     * them in a different class. If you only need them in this test class, then
     * keep them in this test class.
     */

}

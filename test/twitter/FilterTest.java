/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class FilterTest {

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
    private static final Tweet tweet3 = new Tweet(3, "alyssa", "lunch time!", d3);
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    //Written by Tests:
    
    @Test
    public void testWrittenByEmptyList() {
    	//Parition: Empty list
    	List<Tweet> writtenBy = Filter.writtenBy(Collections.emptyList(), "alyssa");
    	assertTrue("expected empty list", writtenBy.isEmpty());
    }
    
    @Test
    public void testWrittenByNoMatch() {
    	//Parition: no tweet by username
    	List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet2), "alyssa");
    	assertTrue("expected empty list", writtenBy.isEmpty());
    }
    
    @Test
    public void testWrittenByMultipleTweetsSingleResult() {
        //Partition: one tweet by username
    	List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "ALYSSA");
        
        assertEquals("expected two tweets", 2, writtenBy.size());
        assertTrue(writtenBy.containsAll(Arrays.asList(tweet1, tweet3)));
    }
    
    //inTimespan tests:
    
    @Test
    public void testInTimespanEmptyList() {
    	//Partition: Empty tweet list
    	List<Tweet> inTimespan = Filter.inTimespan(Collections.emptyList(), new Timespan(d1, d2));
    	assertTrue("expected empty list", inTimespan.isEmpty());
    }
    
    @Test
    public void testInTimespanNoTweetsInSpan() {
    	//Partition: no tweets in given time
    	Instant start = Instant.parse("2016-02-17T13:00:00Z");
    	Instant end = Instant.parse("2016-02-17T14:00:00Z");
    	List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));
    	assertTrue("expected empty list", inTimespan.isEmpty());
    }
    
    
    @Test
    public void testInTimespanMultipleTweetsMultipleResults() {
        //Partition: Multiple tweets in given time
    	Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(testStart, testEnd));
        
        assertFalse("expected non-empty list", inTimespan.isEmpty());
        assertTrue("expected list to contain tweets", inTimespan.containsAll(Arrays.asList(tweet1, tweet2, tweet3)));
        assertEquals("expected same order", 0, inTimespan.indexOf(tweet1));
    }
    
    @Test
    public void testInTimespanBoundary() {
        //Partition: tweets at boundaries
    	Instant testStart = d1;
        Instant testEnd = d2;
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(testStart, testEnd));
        
        assertTrue("expected list to contain boundary tweets", inTimespan.containsAll(Arrays.asList(tweet1, tweet2)));
        assertFalse("should not contain tweet3", inTimespan.contains(tweet3));
    }
    
    //Containing tests:
    
    @Test
    public void testContainingEmptyList() {
    	//Partition: Empty list
    	List<Tweet> containing = Filter.containing(Collections.emptyList(), Arrays.asList("talk"));
    	assertTrue("expected empty list", containing.isEmpty());
    }
    
    @Test
    public void testContainingNoMatch() {
    	//Partition: Given words don't match in the tweet.
    	List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("banana"));
    	assertTrue("expected empty list", containing.isEmpty());
    }
    
    @Test
    public void testContainingMultipleMatchesCaseInsensitive() {
    	//Partition: Multiple tweets containg the given word.
    	List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("TALK"));
    	assertFalse("expected non-empty list", containing.isEmpty());
    	assertTrue("expected list to contain tweets", containing.containsAll(Arrays.asList(tweet1, tweet2)));
    	assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }
    
    @Test
    public void testContainingWordsAsSubstring() {
        //Partition: words appearing as substring should not match
    	Tweet t = new Tweet(4, "foo", "Talkative person", d1);
    	List<Tweet> containing = Filter.containing(Arrays.asList(t), Arrays.asList("talk"));
        
        assertTrue("expected empty list", containing.isEmpty());
    }

    /*
     * Warning: all the tests you write here must be runnable against any Filter
     * class that follows the spec. It will be run against several staff
     * implementations of Filter, which will be done by overwriting
     * (temporarily) your version of Filter with the staff's version.
     * DO NOT strengthen the spec of Filter or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in Filter, because that means you're testing a stronger
     * spec than Filter says. If you need such helper methods, define them in a
     * different class. If you only need them in this test class, then keep them
     * in this test class.
     */

}

# Design Decisions

## ✅ DD1. Tags for Events [3 July 2026]

### Options:

   1. Annotate tags with @Tag
   2. Schema defines which are tags
   3. Method that returns tags for this event

Option 1 is annoying, because then we have to have code that examines annotated record components to find which are tags, and then have to query them to get the tags, and then what are the prefixes for those tags? Are they defined as an annotation parameter?

Option 2 would require more code to support schemas and would require me to know what kind of schemas I want to use.

Option 3 has similar problems to #1, in that we need a way to ensure properties that can be tags are converted to strings in a consistent way. By always using Records (or any class wrapper) for properties that are Tags, we can rely on the wrapper to generate the consistent tag string representation.

### Decision

Option 3, with an interface `Tag` that has an `toTag()` method that prefixes the ID (or record content) with the tag-specific prefix. The EventStore, during append, gets all of the RecordComponents for the event (via record.getRecordComponents()), and for each component, checks (via component.getInterfaces()) that `Tag` is one of the implemented interfaces and, if it is, calls `toTag()` and adds it to the set of tags for that event.

## 🔲 DD2. Tag Prefixes for Tags [7 Dec 2026]

When trying to match against tags with a prefix (in `EventAssert.containsValueForTagNamed`), there's no standard way of converting the name of the Tag implementation to the prefix. Sometimes it's the name of an identifier without the Id suffix, e.g., `MemberId` -> `member`, but for non ID tags (i.e., those not using a UUID underneath), it's all lowercase, e.g., `gameHandle` becomes the prefix `gamehandle:`.

### Options

I don't yet want to commit to adding a Tag::prefix just yet, since I may store things in a different way.

### Decision

Defer this until how Tags are used is more obvious.

## ✅ DD3. EventConsumer becomes EventSubscriber [8 Dec 2026]

When working on a decision context (read model), realized that EventConsumer wouldn't be used, because we will directly query the EventStore and then apply all of the events retrieved to create the read model.
This means that EventConsumer (and its apply method) are only needed when subscribing to new events from the EventStore.

### Decision

Therefore, EventConsumer is really only used in the context of subscriptions, so it becomes EventSubscriber.

## ✅ DD4. Contention of Resource (Resource Safety) vs. Emitting Multiple Events

There's the (plan for a) Processor Automation (Actuator) that will emit a "GameFull" event when the game has just become full.
However, the Game itself must protect its "player slots" resource from contention.
We need to prevent two players who attempt to join and take the last slot before the actuator completes appending the GameFull event, since that happens after the append of PlayerJoined.

### Decision

This means we can't rely on GameFull and must enforce the 4-player-is-full invariant inside the command execution boundary.

### Status

Implemented as invariant in the JoinGameDecisionContext.memberAlreadyInGame().


## ✅ DD5. EventStore Subscribers Pass a QueryPredicate for Desired Events

EventSubscribers don't need every Event that is appended to the Event Log, so we want to let them specify which Events they're interested in.
In other implementations, I've passed a Set<EventType>, but we have a QueryPredicate which can (optionally) specify tags in addition to desired Event Types.

### Decision

Change the signature of the EventStore.subscribe() to require a QueryPredicate.
If, for some reason, a subscriber wants all events, then they're responsible for creating a QueryPredicate that has a Set of all possible EventTypes.
Don't see a need to optimize for that (rare) scenario.

### Status

Completed, however the QueryPredicate naturally became part of the EventSubscriber interface as all subscribers need to specify the events they're interested in via the query. 

## ✅ DD6. Event Interface Should Not Define Tags Method

Currently the Event interface has a default method to make it easy to extract the Tag objects from the Event's payload/content.
This is confusing, because code that does someEvent.tags() makes it look like tags() is a *property* of the Event, instead of being a convenience method.

### Decision

Move the convenience method to somewhere else, likely a base class for EventStore implementations.

### Status

✅ Completed: moved to BaseEventStore abstract class and updated all tests.


## ✅ DD7. Command Decision Context Requires Single Query

Since the decision context will be projected from a set of events, it must also define the necessary Query to retrieve only those events.

### Decision

Decision Contexts define a Query, and when we abstract DC, we will want to the Query part of that interface, and then Deciders (aka Command execute) will no longer execute the query, but instead be handed the events used to derive decision context.
Until then, the DCs will define a way to get the Query.

### Status

✅ Implemented inside of Command: it must return a Query that will be used to fetch the events that the command will use to build its necessary state.


## DD8. `Result` Only has Success and Failure, but Conditional-Append Conflict is a Different Type of Failure [2026-12-28]

Currently I have Result for returning either a success (which would be an Event) or a Failure (with a String-based Reason). That is appropriate for command domain invariant-checking, aka DECIDER
  * SUCCESS: invariants hold 
  * FAILURE: one or more invariants were violated

For event store append, outcomes are:
  * APPENDED: the event was successfully appended (using the append condition)
  * STALE: condition failed (Query returned newer events than what was used to Decide)

For command execution (aka handling), which is the outer flow, we need different outcome states:
  * COMPLETED: decider succeeded and event was appended successfully
  * REJECTED: decider failed due to an invariant violated
  * EXHAUSTED: had to retry due to stale position during conditional append, but ran out of retries 

Note: this leads to a follow-on decision that Commands should not depend on the EventStore, as appending to the EventStore is the responsibility of the Command Executor.

### Example

CanPlayerJoin: game can't be full, member can't already be in the game, member can't be playing more than 3 games? Decider needs these events:
- [not actually needed!] GameCreated with gameHandle Tag: to derive the Game state for deciding is the game full
- Game Full?
  = PlayerJoined(gameHandle): derive how many players are in the Game
- Member Already in Game?
  = PlayerJoined(gameHandle, memberId): derive if player is already in the Game
    * already included in the PlayerJoined(gameHandle) clause above
- Member already playing in 3 Games?
  = PlayerJoined(memberId): derive how many games member is playing

### Status

Not yet started.


## ✅ DD9. Add Clauses to Query (renamed from QueryPredicate)

In order to support more complex queries, e.g., for both "PlayerJoined(gameHandle)" and "PlayerJoined(memberId)", I need proper support for clauses that are implicitly combined with an "OR".

Also dropping "Predicate" from the name as it doesn't support everything that the Java Predicate interface defines.

### Decision

Query.of(EventType...) // in postgres can optimize by using IN for multiple event types
Query.of(EventType, Tag...)
Query.of(EventType, Set Tag)
Query.or(Clause...)

### Example

```java
Query joinGameContextQuery =
    Query.or(
            Query.of(GameCreated.class),
            Query.of(PlayerJoined.class, gameHandle),
            Query.of(PlayerJoined.class, memberId)
    );
```

### Status

Completed 2026-12-29.

## DD10. Command Executor (Dispatcher) Should Return Typed Response [2027-01-01]

What should the result be from dispatching a Command? UI wants to know things like "what member just registered" or "what game did a member join" so it can show (redirect to) the right page.

We could return the StoredEvent, which has all of the Tags, from which the caller can pull out what's needed. Sometimes the caller might want more of a Read Model to display on some confirmation page: but is that the job of the command to return that or is that a separate read model?

### Decision

For now, I'm going to return the StoredEvent, that way the caller can get any Tag that they need.

### Status

Need to have more slices of behavior before making a final decision.

StoredEvent return is in progress.




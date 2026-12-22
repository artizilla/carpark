# Car Park API

Take-home task: a small Spring Boot API that parks cars, tells you how many spaces are left and bills a
car when it leaves. Data lives in memory.

## Run

Needs JDK 25.

```bash
./gradlew bootRun    # port 8080, 100 spaces
./gradlew test
```

Smaller car park: `./gradlew bootRun --args='--carpark.capacity=3'`

## Try it

```bash
curl localhost:8080/parking

curl -X POST localhost:8080/parking -H 'Content-Type: application/json' \
  -d '{"vehicleReg":"AB12 CDE","vehicleType":2}'

curl -X POST localhost:8080/parking/bill -H 'Content-Type: application/json' \
  -d '{"vehicleReg":"AB12 CDE"}'
```

Bad requests get a 400, billing a car that isn't there a 404, and parking the same car twice or parking
in a full car park a 409.

## Assumptions

- Minutes are rounded up, so 61 seconds costs 2 minutes. Otherwise a stay under a minute would be free.
- The extra £1 is added after each full 5 minutes. A small car pays £0.40 for 4 minutes and £1.50 for 5.
- "First available space" is the lowest free number, starting at 1.
- Car size only changes the price. Any car fits any space.
- The brief doesn't give a size, so it's configurable and defaults to 100.
- `ab12 cde` and `AB12CDE` are the same car. I don't check the plate format.
- The sample bill response has a `billId`, so I return a UUID. Bills aren't stored.

## A few decisions

- I used `BigDecimal` for the charge instead of `double`, because doubles and money don't mix well. The
  JSON still shows a plain number.
- `CarPark` is just a priority queue of free spaces and a map of parked cars behind `synchronized`
  methods. Good enough for one instance, and several instances would need real storage anyway.
- On exit the space is freed before the charge is calculated. That's fine while nothing after it can
  fail. With stored bills or real payments I'd split it into two steps.
- Time comes from an injected `Clock`, so the tests don't sleep.

## Questions I'd have asked

- Are partial minutes charged? Is there a grace period?
- Is the £1 charged when a 5-minute block starts or when it ends?
- How many spaces, and are they different sizes?

## With more time

Store bills, move prices to config, add OpenAPI docs and a Dockerfile.

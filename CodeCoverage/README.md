# Coverage - A Metric for Test Suite Quality  

In CS151, I grade students’ JUnit test suites based on an automatically collected metric called coverage. The intuition behind code coverage is: untested parts of the code may still contain faults. If your test suite doesn’t execute certain sections of the program, potential mistakes in those areas can go undetected.

Coverage is a metric which measures the degree to which the source code of a program is executed when a particular test suite is run. A program with high code coverage has more of its source code executed during testing, which suggests it has a lower chance of containing undetected software bugs compared to a program with low code coverage.

Code coverage is a widely respected test quality metric, and achieving high coverage is required in many industries. For example, test suites and their coverage percentages are required to be submitted to the Federal Aviation Administration under airborne software safety laws. However, you will see that code coverage is not a perfect measure of correctness. A test suite with 100% coverage can still miss bugs, as it does not guarantee that all edge cases or logic flaws are exercised.

In this reading, we will learn how to measure code coverage using Hardhat. I will introduce different kinds of coverage and illustrate their strengths and weaknesses. My goal is for you to use this information as a tool to improve your test suites and code quality, while tempering the false sense of security that coverage alone can provide. All code and scripts discussed are available in this repository.

Consider the following running example for calculating a ticket price to an event. The ticket price is discounted if you buy in advance. It applies a time-based discount proportional to the days until the event. For example, on a $150 ticket, buying a ticket 10 days before the event will apply a 20% discount while buying a ticket 1 day before the event will apply a 2% discount. A further 10% discount is applied if the customer is a member. Lastly, ticket price is also discounted for senior citizens (65+) and minors (under 18). This discount is also proportional. A 75 year old customer will receive a 20% discount on a $150 ticket while an 85 year old customer will receive a 40% discount.

```sol
    /**
     * Calculates discount based on customer age and number of days until event
     * @param basePrice Base price of the ticket in wei without any discount
     * @param daysUntilEvent Number of days remaining until the event day
     * @param customerAge Age of the customer
     * @return ticket price in wei discounted based on number of days remaining and potential age and membership discount
     */

    function calculatePrice(uint256 basePrice, uint8 daysUntilEvent, uint8 customerAge) public view returns (uint256) {

        uint256 discount = basePrice * uint256(daysUntilEvent) / maxDiscount; // BUG 1: potential divide-by-zero

        if (isMember[msg.sender]) discount += basePrice / 10;

        if (customerAge >= 65 || customerAge < 18) {
            discount += basePrice * uint256(customerAge - 65) / maxDiscount; // BUG 2: customerAge < 18 causes underflow
        }

        return basePrice - discount;
    }
```

Notice that there are two bugs. First, a divide by zero error can occur when `maxDiscount` is zero. Secondly, line 35 calculates a proportional age discount for senior citizens, but does not correctly calculate a discount for minors. For a `customerAge < 18` , the `discountRate` underflows. We will use these bugs to motivate different types of coverage metrics and to illustrate that coverage is not a perfect metric for correctness. You will see that even a test suite with perfect coverage can miss these bugs.

Now, consider the test suite in `tests/` which executes two cases. Read them carefully and understand which cases are being tested. Run the tests with `npx hardhat test`. You should see:

```bash
  BuyTicket
    Basic
      ✔ Should calculate the correct price one week in advance (283ms)
      ✔ Should calculate the correct price on the day of


  2 passing (286ms)
```

This tells us that the implementation of `calculatePrice` meets the specification described with the two test cases. Notice that our test suite did not trigger either of the bugs. Just because our tests pass, doesn’t mean our code is correct! It is only correct on the specific inputs which we tested. Now, let’s measure the quality of our test suite using code coverage. Run `npx hardhat coverage` to generate a coverage report. 


In this reading, I will discuss different types of coverage metrics, but for now, let’s look at the simplest: line coverage.  The given test suite covered 87.5\% of the lines of code. For a visual representation of which lines were missed, open the corresponding html file in the generated `coverage` directory.

Line 35 is marked in red indicated that it was not covered. This makes sense because in our two tests, the customer ages were 28 and 31 which do not qualify for an age discount and the if-statement on line 34 evaluates to false.

**Exercise**: add an additional test for a senior citizen discount to increase total coverage. A customer who is 70 years old and a member should incur a discount of 20% on a day-of ticket purchase with a base price of 0.05 ether. Write this case as a JavaScript test and add it to the `test/TestBuyTicket` file.

Now, when you rerun `npx hardhat coverage` the report should reflect that you have covered all lines. Congrats! Your test suite has covered 100% of lines.

Code coverage can be measured in various ways, each relating to the coverage of different program elements. The coverage metric we just explored is called **line coverage**, which measures the number of lines executed divided by the total number of lines in the method under test. Even with 100% line coverage, certain bugs may still go undetected, as illustrated by our example. While all tests may pass, the bugs remain unfound! This emphasizes that while line coverage is useful for pinpointing untested areas of your code, it doesn't guarantee that all bugs have been identified.

## Beyond Covering Lines

Now, let's explore other coverage metrics and examine how effectively they correlate with bug detection. To do so, let’s focus on BUG 2 which is executed when the customer age is less than 18. Our tests only covered cases with ages greater than 18. Although we executed the age discount condition in lines 34-36, we only executed the first predicate of the or statement. A finer grained metric of coverage which measures the predicate coverage would have reported this discrepancy. Branch coverage measures exactly this: whether each possible branch in every decision structure (e.g., if, else, switch cases) has been executed at least once during testing. Branch coverage is stronger than line coverage because it ensures that each logical branch (not just each line of code) is tested. 

Let’s go back to our generated coverage report and inspect branch coverage. Reopen the html file in your browser. Line 32 indicates that the else branch has not been covered. This makes sense because all three of our test cases include membership discounts. The else non-member case is never executed. This illustrates one of the weaknesses of line coverage. The else branch is not explicitly written as a separate line of code and thus is not measured separately in the line coverage metric. To achieve 100% line coverage, we only needed to include cases which execute the isMember == true case. Branch coverage accounts for this discrepancy. The metric requires the test code to execute both the member and non-member cases to achieve 100% branch coverage.

The coverage report should indicate that you've covered 4/6 branches, but there are only two if-statements in the program. Take a moment to consider what those 6 branchs might be. 

**Exercise** write down all six branches in the program and add a test case to cover at least one more branch. Is it possible to cover all branches? 

<details>
  <summary>hint</summary>
  No! Consider the branch `customerAge >= 65 and customerAge < 18` This case represents when both predicates in our or condition evaluate to TRUE. However, this is impossible! There is no possible integer value for customerAge which is >= 65 AND less than 18. We call this case infeasible. Branch infeasibility is a common occurrence, and in general is very difficult to statically predict. 100% branch coverage is not always possible. 
</details>

### Covering More Coverage Metrics: Statements, Edges, and Paths 

There are many other coverage metrics beyond line and branch coverage that we can explore. One common metric is statement coverage. Statement coverage is similar to line coverage, but a bit more fine grained. A statement in Solidity is the most basic unit of execution that performs an action. The following are examples of statements in Solidity:
- Declarations: `uint256 x = 100;`   
- Assignments: `x = 15;`  
- Expression statements: `emit Withdrawal(amount, block.timestamp);`   
- Conditional statemets: `if (isMember[msg.sender]) discount += basePrice / 10;`   

Statements are typically terminated with a semicolon. Programmers usually put one statement on each line, but this is not always the case. For example, the following code has two statements, but only one line:
`uint256 x = 10; emit Withdrawal(x, block.timestamp);`

A statement coverage metric would consider these two statements separately while a line coverage metric would not.

A stronger and perhaps a more interesting metric is **Path Coverage**. Path coverage aims to ensure that all possible paths through a program's control flow are executed at least once during testing. A path is defined as a sequence of branches taken through the program, from the start point to an endpoint, which represents a unique way the program could execute based on different input or conditions. For example, the first test takes the following path through calculatePrice: (lines 28-31, true branch of line 32, false branch of line 34, and line 38) 

If that was difficult for you to parse, you're not alone! Denoting a program path using line numbers and True or False branch evaluations isn't particularly intuitive.

To visualize all possible paths more naturally, we can represent code as a **Control Flow Graph (CFG)**. A CFG is a directed graph with each node representing groups of one or statements and edges representing flows between them. Consider the CFG for `calculatePrice`: 

![CFG](images/cfg.png)

 The path for the first test can now be easily represented as a path through the CFG:

![PATH](images/cfg-path.png)

 This an example of how different program representations offer distinct advantages for analysis. It might not be obvious what all the possible paths are while looking at the source code, but a control flow graph clearly shows this. The last metric I will introduce is **Edge Coverage**, which aims to ensure that each edge in the CFG is executed at least once during testing. Edge coverage operates on the CFG, but is weaker than path coverage. 


To solidify your understanding of path coverage, consider the following questions:
1. What are all of the branches in the program?
2. What percent path coverage does our test suite currently achieve? What about edge coverage?
3. What tests would we need to add to achieve 100% path coverage?
4. How many paths does a program have? What is the relationship between the number of paths in a program and the number of branches?
5. How would the CFG of a program with a loop look? What about a the CFG for a program with recursion? Does your path calculation from the previous question still hold?
6. How are statements grouped to form nodes in the CFG? (hint: lookup basic blocks) 


Before we conclude, draw your attention to BUG 1: a division by zero that is triggered with `maxDiscount` of zero. Even with a test suite the most achieves coverage of every feasible path, this fault may go undetected. Testing different input values which do not affect program flow is also important for high quality test suites. 
For CS383 Students: please sumbmit the following files on Gradescope.

1. File with answers to the above questions.
2. testBuyTicket.js


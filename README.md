# README for Banking App Part 1
Author: Mara Gheorghe, Politehnica University of Bucharest
The checker and the tests were provided by the Object-Oriented Programming team.

## Overview
The first part of the assignment is about designing a program that stores and processes all basic data in a bank, including a history of transactions for each user. The program must also process different commands received in JSON format using the classes in "fileio"*, converting them into a Command object.

## Structure

### "bankdata" package
1. The Bank has:

        fields: 
        - lists of users and merchant (commerciant) groups
        - a LinkedHashMap that links each currency to a different number
        - a matrix of Double values that stores the exchange rate between any 2 currencies
        - a CommandProcessor that processes command input

        methods:
        - a constructor that extracts information about users and merchant groups from the ObjectInput class input
        - 2 private methods that process the ExchangeInput: asigning numbers to currecies and computing exchange rates that were not directly given in the input  
        - sumConvert(): converts a sum from a currency to another
        - methods that find a User/Account/Card based on a field (email, IBAN number, card number, account alias)
        - userOwnsAccount(email, iban) that checks is the user with the given email owns the account with the given IBAN
        - executeCommands(output, ArrayList<CommandInput>) that, for each CommandInput, calls CommandProcessor to create a command that is then executed if possible 

2. A User has:

       fields:
       - a first and last name
       - an email
       - a list of accounts
       - a list of transactions

        methods:
        - a contructor that extracts user information from a UserInput object
        - addTransaction(): add a given transaction to the list
        - getCard(): finds the card with a given card number
        - convertJSON(): converts user data into a JSON object fit for output
        - getTransactionsJSON(): converts the list of transaction into a JSON object fit for output

3. An Account is a Visitable object that has:

        fields:
        - an alias
        - a randomnly generated IBAN number
        - a balance
        - a currency
        - a type ("savings" or "classic")
        - a minimum balance
        - a list of cards
        - a list of online payment transactions

        methods:
        - a contructor that extracts account information from a Commandinput object
        - addPayment(): adds an online transaction to the list
        - convertJSON(): converts account data into a JSON object fit for output
        - getCard(): finds the card with a given card number
        
    * A SavingsAccount is an extension of the Account class that also has:
        - an interest rate
        - addInterest(): increases the account balance based on the interest rate

4. A Card or a OneTimeCard has:

          fields:
          - a randomly genereted card number 
          - a status
          - an owner (the account that owns it)
          - a user that the owner belongs to
          - the timestamp at which the card's status was changes
          - boolean exists: used to make a soon-to-be deleted card not appear in the output right before deletion

          methods:
          - convertJson(): converts card data into a JSON object fit for output
          - hasBeenUsed(): the one time card is deleted and a new card is created to replace it. this generates 2 transactions in the user's transaction log 
          - updateStatus(): updates the card's status after a payment:
                - if the card is frozen, it remains that way
                - if the accounts balance has become equal or smaller than its minimum balance, the card is frozen
                - if the difference between the accounts balance and its minimum balance is equal or smaller than 30, the cards status is set to "warning" 
                - if that difference later increases past 30, the card status is reset to "active"
                

### "commands" package
1. Each Command has constructor that receives the data it needs to store for execution and an execute() command that also adds transactions to a user if needed.
2. The CommandProcessor has:
    - a bank it takes data from
    - an ArrayNode object where it stores all output;
    - createCommand(CommandInput) returns a new Command created from a Commandinput object


### "transactions" package
Each Transaction has:

      fields:
      - a timestamp
      - a description
      - various other fields depending on the type of transaction
      
      methods:
      - convertJSON(): converts transaction data into a JSON object fit for output
      - roundedAmountCeiling(amount): rounds an amount to the bigger value with MAX_DECIMALS = 13 decimals 
      - concernsAccount(IBAN): checks if the transactions involved the account with the IBAN number
      - setCardNumber(number): allows transactions to change their cardNumber field if they have one

### Visitor Pattern - "visitorPattern" package
1. A Visitable class has the possibility to accept a visit from a Visitor object with an optional specified amount of money
2. A Visitor class can either visit an Account using a specified amount of money, or a splitPayment Command object that stores an list of accounts and a list of corresponding amounts to use for the visit action:
   * a PaymentVisitor reduces the balance of account(s) by the amount(s) given
   * a ReceiveVisitor raises the balance of account(s) by the amount(s) given

 * - the "fileio" and "utils" packages, the tests and the checker were implemented by the OOP team 
# Index

> [!WARNING]
> The docs are always up-to-date with the current
> version whether it is stable or not.
> Refer to [the changelog](../changelog.md) to see the features
> which the current stable versions supports.

-   **[Index](#index)** <- you are here.
-   **[Examples](#examples)**
-   **[Syntax](#syntax)**
    -   _[Comments](#comments)_
    -   _[Assignment Operators](#assignment-operators)_
    -   _[Types](#types)_
        -   [Number](#number)
        -   [Booleans](#bools)
        -   [Strings](#strings)
            -   [Escaping Characters](#escaping-characters)
        -   [idk](#idk)
    -   _[Operators](#operators)_
        -   [Overloaded Operators](#overloaded-operators)
           -   [String Operations](#string-related)
           -   [Array Operations](#array-related)
    -   _[Blocks](#blocks)_
    -   _[Chaining](#chaining)_
-   **[Keywords](#keywords)**
-   **[Symbols](#symbols)**
    -   **[Variables](#variables)**
        -   _[Definition](#definition)_
        -   _[Usage](#use)_
    -   **[Arrays](#arrays)**
    -   **[Functions](#functions)**
        -   _[Definition](#definition-1)_
        -   _[Calling](#calling)_
            -   [Spread Operator](#spread-operator)
        -    _[Referencing](#referencing)_
        -   _[Parameters](#parameters)_
            -   [Higher-Order Functions](#higher-order-functions)
                -   [Synthetic Arguments](#synthetic-arguments)
            -   [Optional Arguments](#optional-arguments)
            -   [Variadic Arguments](#variadic-arguments)
            -   [Default Arguments](#default-arguments)
        - _[Multi-line Function Definitions](#multiline-functions)
        - _[Lambdas](#lambdas)_
        - _[Argument Extension](#argument-extensions)_
        - _[Continuous Functions](#continuous-functions)_
        - _[Function Linking](#function-links)_
    -   **[Reassignment](#reassignment)**
        -   _[Swapping](#swapping)_
        -   _[Reassignment Quirk](#variable-reassignment-quirk)_
    -   **[Export](#export-syntax)**
    -   **[Modifiers](#modifiers)**
-   **[If Statements](#if-statements)**
    -   _[Basic If](#basic-if)_
    -   _[mara (else)](#mara-else)_
    -   _[mara (else) with if](#mara-else-with-if)_
    -   _[Ternary Ifs](#ternary-ifs)_
    -   _[Shorthand Ifs](#shorthand-ifs)_
-   **[Cav Statements](#cav-statements)**
    -   _[Basic Shape](#basic-shape)_
    -   _[Equality](#equality)_
    -   _[Short Circuiting](#short-circuiting)_
    -   _[Value Producing](#value-producing)_
-   **[Loops](#loops)**
    -   _[Nikhil Loops (While Loops)](#nikhil-loops-while-loops)_
    -   _[Colonize Loops (For Loops)](#colonize-loops-for-loops)_
        -   [Colonize with (For Each)](#colonize-with-for-each)
    -   _[Control Flow](#control-flow)_
-   **[Error Handling](#error-handling)**
    -   _[Throw an Error](#throw-an-error)_
    -   _[zama zama (Try) chaai (Catch) Block](#zama-zama-try-chaai-catch-block)_
-   **[Scopes](#scopes)**
    -   **[Shadowing](#shadowing)** 
-   **[Tsea (Import) and Exporting Files](#tsea-import-and-exporting-files)**
-   **[Advanced](#advanced)**
    -   _[Snippet Strings](#snippet-strings)_ 
-   **[Arrow Syntax Table](#arrow-syntax-table)**

# Examples

These examples tend to use multiple different features at once.
See the relevant sections for more in depth explanations of each feature used.



# Syntax

It's simple really, to start off with:

All lines (unless block open and close) must end in an exclamation mark. because why aren't you screaming your code.

```jaiva
maak a <- 10!
```

## Comments.

Single line comments start with an `@`

```jaiva
@ single line comment
```

And multi line comments open and close with the `{` `}`

```jaiva
{
    wus good shawty
    - stfu
}
```

### Documentation

If you're using something like vscode and would like to document your [variables](#variables) or [functions](#functions), you can use the following syntax

```jaiva
@* My lovely variable.
maak a <- 10!
```

For more information on JaivaDoc, see [JDoc.md](/docs/JDoc.md)

## Assignment operators

`<-` Is the basic assignment operator in this language. Any assignment you do is with this.

Accept for arrays, thats specifically `<-|` (See [Arrays](#arrays))

And also for throwing errors, thats `<==` (See [Throw an error](#throw-an-error))

## Types

In terms of actual types, Jaiva doesnt have type syntax like Java or TypeScript. This is a loosely typed language. However some functions do error when you do not provide the correct type, so keep that in mind.

### Number

This is just any integer (`integer` or `long`) or real number (`double`)

They don't need any special format, you can just type the number out to use it

```jiv
maak b <- 10!
maak c <- 9.321!
maak d <- 100392394823423L!
@ you could also specify a double by ending in a d
maak z <- 10d! @ Parses as 10.0
```

(also scientific notation is supported)

```jiv
maak b <- 1e4! @ This gets parsed as 10000
```

even binary, hex and octal notation is supported! (it always gets parsed as an integer)

```jiv
maak c <- 0b1010!    @ Integer 10 in binary
maak d <- 0xA!       @ Integer 10 in hexadecimal
maak e <- 0c12!      @ Integer 10 in Octal. (yes 0c.)
```

### Bools

`true` and `false` are supported, but so are `aowa` (maps to false) and `yebo` (maps to true). because come on now this is just cool.

They don't need any special format, you can just type the bool out to use it

```jiv
maak b <- aowa!
```

### Strings

Strings, stolen straight from Java use `"` (double quotes) to start and end a string.

These are the only characters for strings. No string literals or multi line strings because wtf dawg.

```jiv
maak b <- "String"!
```

To get the length of a string use the `~` operator

```jiv
maak b <- "let's good"!
khuluma(b~)! @ returns 10
@ You can't get the length of a string directly. via "string"~
```

There are also [Snippet String](#snippet-strings) but thats a bit advanced.

#### Escaping characters

To escape characters in a string use the `$` symbol.

```jiv
maak b <- "String$n"!
```

Table of escape characters

| character              | escape sequence |
|------------------------|-----------------|
| `=`                    | `$=`            |
| `,`                    | `$,`            |
| `!`                    | `$!`            |
| `@`                    | `$@`            |
| `\n` (new line)        | `$n`            |
| `\t` (tab)             | `$t`            |
| `\r` (carriage return) | `$r`            |
| `\b` (backspace)       | `$b`            |
| `\f` (form feed)       | `$f`            |
| `"` (double qoutes)    | `$"`            |
| `$`                    | `$$`            |

### idk

This is a constant and value which is itself, the universal Jaiva representation of nothing.

While it is, a value, it is the absence of a value. Many constructs whether it receives idk
implicitly or explicitly, treat it the exact same (there is no difference), and further more 
[Library Symbols](Libraries.md) such as things like `m_log`, instead of returning something to
represent `NaN` or likewise, will return idk. (Always read the docs it specifies. Sometimes. lol.)

[See Operators](#operators)

```jaiva
maak a <- idk!  @ Using idk as a value
maak b!         @ Creating a variable with no value assigns idk to it
maak c <- 10!

khuluma(a = idk)! @ true
khuluma(b = idk)! @ true
khuluma(c != idk)! @ true

kwenza func(t?) ->
    khutla t!
<~

khuluma(func())! @ Prints idk, as the parameter t did not get a value.
```

> [!NOTE]
> In the case of passing `idk` into a function call, unless the parameter is marked as optional, you cannot pass `idk` into a required parameter.

## Operators

| operation                                          | operator |
|----------------------------------------------------|----------|
| modulu                                             | `%`      |
| exponentiate                                       | `^`      |
| division                                           | `/`      |
| multiplication                                     | `*`      |
| addition                                           | `+`      |
| subtraction                                        | `-`      |
| unary minus                                        | `-`      |
| is equal to (not double equals)                    | `=`      |
| is not equal to                                    | `!=`     |
| greater than (and equal to)                        | `>` `>=` |
| less than (and equal to)                           | `<` `<=` |
| logical AND                                        | `&&`     |
| logical OR                                         | `\|\|`   |
| Logical NOT (Negation)                             | `'`      |
| Logical Identity (Returns the same value as input) | `;`      |
| bitwise AND                                        | `&`      |
| bitwise OR                                         | `\|`     |
| bitwise XOR                                        | `#`      |
| braces for ordering                                | `(` `)`  |
| bitshift left                                      | `<<`     |
| bitshift right                                     | `>>`     |
| hexshift left                                      | `<x`     |
| hexshift right                                     | `>x`     |
| gamble (picks either left or right, 50/50)         | `><`     |
| String/Array containment check/[idk](#idk) check   | `?`      |

> [!NOTE]
> There is no "truthiness".

> [!NOTE]
> Where other languages use `!` as logical NOT as a prefix to the expression. Jaiva uses `'` as a logical NOT as a `post`fix expression. Where a normal language would right `!(var != 3)` in Jaiva the equivalent is `(var != 3)'`

> [!NOTE]
> Similarly. Jaiva uses `^` for exponentiation. and `#` for XOR

> [!NOTE]
> For the gamble operator, the actual chance of certain expressions depends on
> whether you brace them up or not. e.g. `a >< b >< c` gets parsed as `(a >< b) >< c`
> Where, a and b have a 25% chance and c has a 50% chance. It's not uniform and doesnt
> try to be.

### Special Operators

(Otherwise Syntax Sugar)

This is just a list of operators which resolve to something specific

| Operation            | Input Value | Parsed As       |
|----------------------|-------------|-----------------|
| Unary Minus          | `-value`    | `-1 * value`    |
| idk check*           | `value?`    | `value = idk`   |
| idk check* (inverse) | `value?'`   | `value != idk`  |
| Logical NOT          | `value'`    | `value = false` |
| Logical Identity     | `value;`    | `value = true`  |

> [!NOTE]
> The idk check only works if there is no right hand side input. If there is, then it
> works as the `?` operator defined in [String operations](#string-related). A containment
> check.

### Order of Operations

All Operations follow this exact order:

1. Exponentiation (Highest precedence)
2. Division, Multiplcation, Modulo
3. Addition, Subtraction
4. Bit/Hex Shifts
5. Bitwise Operators
6. Comparisons
7. Logical Operators (Lowest precedence)

Use `(`braces`)` to change the order however you wish. (Espeically since sometimes this shit doesnt wanna work)

### Overloaded Operators

#### String-related

1.  Concatenation

    `"a" + "string"` _returns_ **`"astring"`**

    `1 + "string"` _returns_ **`"1string"`**

    `"string" + 1` _returns_ **`"string1"`**

2.  Substring (first occurance)

    `"string" - "tri"` _returns_ **`"sing"`** (removes the first occurrence of rhs from the lhs.

    `"string" - 2` _returns_ **`"stri"`**

    `2 - "string"` _returns_ **`"ring"`**

3.  Multiplication

    `"String" * 3` _returns_ **`"StringStringString"`**

4.  Substring (all occurances)

    `"remove all es please" / "e"` _returns_ **`"rmov all s plas"`** (removes ALL occurences of rhs from the lhs.)

    `"Hello ong World" / 2` _returns_ **`"Hello o"`** (returns the substring in the range _[0, (lhs length)/rhs)_ )

    `4 / "Hello ong World"` _returns_ **`"lo ong World"`** (returns the substring in the range _[(rhs length)/lhs, rhs.length-1)_ )

    And of course, you can compare strings to each other using `=` and `!=`

5.  Contains

    `"string" ? "tri"` _returns_ **`true`** (checks if the left-hand string contains the right-hand string)

    `"string" ? "xyz"` _returns_ **`false`**

Also you can go nuts and compound them together

```jaiva
maak output <- 2 - "hello" - 2!
@ Output holds "l"
```

#### Array-related

[See Arrays](#arrays)

provided `arr` is defined as:

```jaiva
maak arr <-| 1, 3, 10, "fwe", aowa, arrLit()!
@ Or using arrLit only
maak arr <- arrLit(1, 3, 10, "fwe", aowa, arrLit())!

maak arr2 <-| 12, "fwe", 3, true!

khuluma(a)! @ Prints [1, 3, 10, "fwe", aowa, []]
```

1. Array sublist

   `1 - arr` _returns_ **`[3, 10, "fwe", aowa, []]`**

   `arr - 1` _returns_ **`[1, 3, 10, "fwe", aowa]`**

2. Repetition

   `arr * 2` _returns_ **`[1, 3, 10, "fwe", aowa, [], 1, 3, 10, "fwe", aowa, []]`**

   `2 * arr` _returns_ **`[1, 1, 3, 3, 10, 10, "fwe", "fwe", aowa, aowa, [], []]`**

3. Contains

   `arr ? "tri"` _returns_ **`false`** (checks if the left-hand array contaisn the right hand value inside it.)

   `arr ? false` _returns_ **`true`** (recall `false` and `aowa` are identical.)

4. Intersection

   `arr && arr2` _returns_ **`["fwe", 3]`** (The intersection between the 2 arrays.
   not sure about the order however it seems more dependant on RHS)

Also you can go nuts and compound them together

```jaiva
maak output <- 2 - arr - 2!
@ Output holds [3, 10, "fwe", aowa]
```

## Blocks

Blocks are defined by the `->` and `<~` symbols. The `->` symbol opens a block, and the `<~` symbol closes it.

I think this is where jaiva deviates from normal programming languages, Especially since your usual `{` `}` is reserved for comments.

> [!NOTE]
> You can have multiple blocks in a single line, but this is not recommended. It makes the code hard to read. (And i dont think i implemented or tested that case, ur crazy if u think im finna allow that )

> [!NOTE]
> You can only have a block after like, an if, or a function and whatever, you cant just open an new arbitrary block in the middle of your code. This is a design choice, and i think it makes sense.

```jiv
if (a = 10) ->
   @ inner code
<~
```

## Chaining

In Jaiva you have array indexing with `[]` (See [Arrays](#arrays)) and function calling with `()` (See [Functions](#functions))

Naturally, you can make some code like this:

```jiv
kwenza returnArray() ->
    maak arr <-| 10, 39, returnArray, 4!    @ Creates an array with values and at index 2, contains a reference to itself.
    khutla arr!
<~
```

Instead of assigning each value returned to a variable, you can chain array indexing and function calls together, multiple times, in any order or any fashion

```jiv
returnArray()[1]!               @ holds 39
returnArray()[1 + 1]!           @ ([1+1] becomes [2]) holds the referencing to itself, allowing it to call itself.
returnArray()[-1 + 3]()!        @ ([-1+3] becomes [2]) returns the same array.
returnArray()[2]()[4/2]!        @ ([4/2] becomes [2]) holds the exact same reference to itself, allowing infinite calls to itself

@ holds the exact same reference, every time.
returnArray()[2]()[2]()[2]()[2]()[2]()[2]()[2]()[2]!
```

One of my favourite examples is the infinity function

```jiv
kwenza infinity() ->
    khutla infinity!
<~

infinity()!             @ Returns itself
infinity()()()()!       @ Returns itself
infinity()()()()()()()()()()()()()()()()()()()()()()! @ Still returns itself.
```

Jaiva's Interpreter however will take a while to resolve this mess of code when the chaining gets absurdly long. But if you give it time it will work.

# Keywords

Alot of the keywords refer to words from South African languages, so if you happen to know one, you've got the advantage
here's a cheat table though

| keyword   | meaning                      | use in jaiva                                                  | language origin       | reference                                   |
| --------- | ---------------------------- | ------------------------------------------------------------- | --------------------- | ------------------------------------------- |
| maak      | "make"                       | variable declaration keyword                                  | Afrikaans             | [Variables](#variables)                     |
| aowa      | "no"                         | `false`                                                       | Sepedi                | [Bools](#bools)                             |
| yebo      | "yes"                        | `true`                                                        | Zulu                  | [Bools](#bools)                             |
| if        | -                            | conditional execution keyword                                 | English               | [If Statements](#if-statements)             |
| mara      | "but"                        | keyword to start an `else` block                              | Sesotho               | [Mara (else)](#mara-else)                   |
| kwenza    | "does"                       | function definition keyword                                   | Zulu                  | [Functions](#functions)                     |
| khutla    | "return"                     | function return keyword                                       | Zulu                  | [Functions](#functions)                     |
| colonize  | -                            | loop constructs (for loop and for-each loop)                  | English               | [Colonize loops](#colonize-loops-for-loops) |
| nikhil    | -                            | while loop keyword                                            | it's a name, not sure | [Colonize loops](#colonize-loops-for-loops) |
| zama zama | "try"                        | try block                                                     | Zulu (informal?)      | [Errror Handling](#error-handling)          |
| cima      | "turn off"                   | keyword to throw an error                                     | Zulu                  | [Throw an error](#throw-an-error)           |
| chaai     | "oh no" (subjective meaning) | catch block                                                   | lowkey dont know      | [Error Handling](#error-handling)           |
| voetsek   | "fuck off"                   | `break` keyword                                               | Afrikaans             | [Control flow](#control-flow)               |
| nevermind | -                            | `continue` keyword                                            | English               | [Control flow](#control-flow)               |
| with      | -                            | keyword used to define for each loop along with colonize      | English               | [Colonize loops](#colonize-loops-for-loops) |
| tsea      | "take"                       | keyword to import symbols from another file                   | Sepedi                | [Tsea](#tsea-import-and-exporting-files)    |
| idk       | -                            | This is a special keyword, as it also acts as a value. (null) | English               | [idk](#idk)                                 |
| however   | -                            | (`else` keyword in a ternary)                                 | English               | [Ternary ifs](#ternary-ifs)                 |

# Symbols

When the docs or jaiva itself reference a **symbol** it is simply a 
[Function](#functions) or [Variable](#variables).

These are THE corner stone of jaiva. and i mean i guess you'd know what a symbol is if 
you've coded a day in your life.

Essentially anything that can be
- named
- referenced
- exported
- documented with [JDoc](JDoc.md)

is a symbol.

## Variables

Variables are [scoped](#scopes) constructs.

See [Globals](/docs/Libraries.md) for a list of global variables that are available to you.

### Definition

```jiv
maak (variable name) <- (value)!
```

Simple asf

```jiv
maak a <- 20!           @ number
maak var1 <- "string"!  @ string
maak var5 <- aowa!      @ boolean
maak f!                 @ define without a value.
```

Also a neat feature, since only a specifc set of chars are reserved, this allows for some weird variable names that is allowed.

| Statement                                 | Variable Name |
|-------------------------------------------|---------------|
| `maak a b <- 10!`                         | `a b`         |
| `maak a  b <- 100!` (diferent from above) | `a  b`        |
| `maak b... <- 20!`                        | `b...`        |

And more crazy combos you can come up with. if it doesnt result in a generic Java error, it's probably valid. Go wild.

### Use

```jiv
maak a <- 20!
maak b <- 10!
maak c <- a + b! @ 30
```

##  Arrays

Arrays aren't really themselves a "symbol" however they are extremely integrated with
variables and functions, as they have dedicated syntax geared towards them.

**Arrays are 0-indexed. This isn't Lua afterall**

**Array literals do not exist. Sorry not sorry.**

```jiv
maak a <-| 20, 23, 56, 324, 354!
maak b <-|! @ Empty array.
```

Yknow. Then you can access elements of the array using the `[]` operator.

```jiv
maak a <-| 20, 23, 56, 324, 354!
maak b <- a[0]! @ 20
```

To get the length of an array use the `~` operator.

```jiv
maak a <-| 10, 23, 984!
khuluma(a~)! @ returns 3
```

There is a function, which allows you to create an array literal on the fly:

```jiv
maak a <- arrLit(10, 23, 984)!
@ Same as
maak a <-| 10, 23, 984!
```

Then there's spreading arrays into functions, but thats in [Argument Spreading](#spread-operator)

## Functions

Functions are [scoped](#scopes) constructs.

See [Globals](Libraries.md) for a list of global functions that are available to you.

### Definition

Functions are defined using the `kwenza` keyword, and return values using the `khutla` keyword.

```jiv
kwenza addition(param1, param2) ->
    khutla (param1 + param2)!
<~
```

If no value is present after the keyword, it is equivalent to returning [idk](#idk)

```jiv
khutla!
@ is identical to
khutla idk!
```

### Calling

Just like any other language, you can call a function by just using the name of the function and passing in the parameters.

```jiv
maak a <- 10!
maak b <- 20!
maak c <- addition(a, b)! @ 30
@ or
maak c <- addition(10, 20)! @ 30
```

Function parameters can take any type of variable, including arrays and other functions.

#### Spread Operator

See [Arrays](#arrays) for more information on arrays.

The spread operator (`:::`) allows you to spread the elements of an array into individual 
arguments when calling a function.

```jiv
maak arr <-| 10, 20, 30!

kwenza sum(param1, param2, param3) ->
    khutla param1 + param2 + param3!
<~

maak result <- sum(arr:::)! @ This is equivalent to sum(10, 20, 30)
```

It works best when paired with [Variadic Arguments](#variadic-arguments), otherwise other arguments will be
effectively discarded

```jiv
maak arr <-| 10, 20, 30!

kwenza sum(<-params) ->
    maak total!
    colonize (param with params) ->
        total <- total + param!
    <~
<~

kwenza sum2(a, b) ->
    khutla a + b!
<~

maak result <- sum(arr:::)! @ This works perfectly, as sum takes in a variadic parameter
maak result2 <- sum2(arr:::)! @ Will be 30, as only the first 2 elements of arr are consumed and the last elemnt is discarded.
```

And a more in depth example of this behaviour

```jiv
maak arr <-| 1, 4, 3!

kwenza sub(p, q) ->
    khutla p - q!
<~

maak result <- sub(arr:::, 2)!
```
>   In the above call, the spread operator expands to 1, 4 and 3 before the function is called.
>   Therefore the second parameter given which was 2, is giuven as the 4th parameter to the function.
>    Effectively making the function call sub(1, 4, 3, 2), However since the function only takes in 2 parameters,
>    the 3rd and 4th parameters are discarded.
    
>    Therefore, result will be -3 sub(1, 4)
    
>    Parameters are read left to right, and when a spread operator is used, it expands the array elements in place,
>    pushing any subsequent parameters to the right.

And a shorter example using [lambdas](#lambdas)

```jiv
maak arr <-| "hello", " ", "world"!

khuluma( (f~(arr):arr~)(arr:::) )!
```

>   In this example, we define a lambda function that takes an array and returns its length.
>   However, when we call this lambda with the spread operator, it expands the array elements into individual arguments.
>   The lambda instead receives each string as a separate argument rather than a single array
>   and since the lambda expects a single array parameter, the extra arguments are discarded.

>   Therefore, it will return the length of the first argument "hello", which is 5.

It is up to the function's definition to handle the parameters correctly, otherwise out of bounds parameters will be discarded.

The only exception to this is when the function takes in a [Variadic Argument](#variadic-arguments), in which case all parameters after the spread operator 
will be consumed into the variadic parameter as an array and any other parameters before and/or after will be assigned normally.

Also yes, you can spread multiple arrays multiple times in a single function call.

```jiv
maak arr1 <-| 1, 2, 3!
maak arr2 <-| 4, 5, 6!
kwenza combine(<-params) ->
    khutla params!
<~
maak result <- combine(-1, 0, arr1:::, arr2:::, 7, 8)! @ result is now [-1, 0, 1, 2, 3, 4, 5, 6, 7, 8]
```

### Referencing

You can reference a function by excluding the parameter braces.

```jiv
khuluma(additon)! @ This will print to the console, the function's definition. So "addition(param1, param2)"
```

And you can pass this reference as a value anywhere you want really

(See [Higher-Order Functions](#higher-order-functions) for passing function references in other functions)

```jiv
maak new <- addition!   @ This will mkae the variable new hold the reference to the function addition
khuluma(new(10, 10))!   @ Now new can be used as a function, and will act exactly like addition
khuluma(new)!           @ Printing new will give you the original function's declaration so "addition(param1, param2)"
```

And some more funky examples

```jiv
kwenza anotherFunc() ->
    khutla 10!
<~

maak t <- anotherFunc!  @ This assigns t, the reference to anotherFunc
anotherFunc <- khuluma! @ This reassigns anotherFunc as a reference to khuluma

khuluma(t)!             @ Print "anotherFunc()"
khuluma(t())!           @ Prints 10
khuluma(anotherFunc)    @ Prints "khuluma(msg, removeNewLn?)"
anotherFunc("hello")!   @ Prints "hello" (Since this is just khuluma.)
```

### Parameters

#### Higher-Order Functions

You can pass functions into other functions, although there is the `F~` sigil, which forces the interpreter to hard fail
if it was not given a callable input (function)

`V~` is available for variables, but its not needed as without this typing, its always assumed to be a variable

```jiv
kwenza function(F~ref) ->
    khutla ref()!
<~

kwenza returnNum() ->
    khutla 100!
<~

khuluma(function(returnNum))! @ prints 10
```

##### Synthetic Arguments

Now, lets say you have a higher-order
function who you know will only be called in a specific way.

e.g.

```jiv
kwenza func(F~higher) ->
    maak a <- 10!
    maak c <- a + 20!
    maak b <- c / 2d!
    
    khutla higher(a, b, c)!
<~
```

You can instead, make a synthetic args, where:
- You pass the shape of the function call right at the parameter definition
- Any variable or function references (length + spreading allowed) will be automatically made for you
- you call it via `F~~paramName` syntax, where it can be anywhere like a normal function call.


```jiv
kwenza func(F~higher(a, b, c)) ->
    @ a, b and c get defined for you.
    a <- 10!
    c <- a + 20!
    b <- c / 2d!
    
    @ The function can still be called normally if you like
    higher(a, b, c)!
    
    khutla F~~higher! @ Calls how the signature looks
<~
```

The variables that are created will always have the `alt` modifier. See [Modifiers](#modifiers)

Only caveats are currently:
- It has to be a normal function call (the parameter), it cannot have a length or spread (it can be [Optional](#optional-arguments))
- The parameters have to be bare references which can be, a function call, or just a reference, with [Spreading](#spread-operator) or length operator. (No expressions or compounded calls like [Chaining](#chaining))

Other than that you can really go wild

```jiv
kwenza func(F~param(a, b(), c~, c)) ->
    a <- 19!
    b <- f~() : "D"!
    c <- arrLit(1, 2, 3)!
    khuluma(F~~param)!

    a <- c!
    b <- f~() : >-"what the fuck %<a>%"!
    c <- F~~param!

    khuluma(F~~param)!
<~

func(f~(a, b, c, d) : >-"lol weird ass '%<a>%' '%<b>%' '%<c>%' '%<d>%'")!
```

Outputs:

```jiv
lol weird ass '19' 'D' '3' '[1, 2, 3]'
lol weird ass '[1, 2, 3]' 'what the fuck [1, 2, 3]' '67' 'lol weird ass '[1, 2, 3]' 'what the fuck [1, 2, 3]' '3' '[1, 2, 3]''
```

> [!NOTE]
> I highly recommend against it (confusion), but if you do end up nesting synthetic params, you can
> call the shadowed parameter via `F~~\shadowed`. See [Shadowing](#shadowing)

If you don't want the interpreter to create the variables for you, you can append a `#` at the end of the parameter
it shouldn't autocreate.


```jiv
kwenza func(F~param(a#, b()#, c~#, c#)) ->
    @ Due to the hashtags, we need to create the references.
    maak [alt] a <- 19!
    maak b <- f~() : "D"!
    maak [alt] c <- arrLit(1, 2, 3)!
    khuluma(F~~param)!

    a <- c!
    b <- f~() : >-"what the fuck %<a>%"!
    c <- F~~param!

    khuluma(F~~param)!
<~

func(f~(a, b, c, d) : >-"lol weird ass '%<a>%' '%<b>%' '%<c>%' '%<d>%'")!
```

This is useful when you need to input into constructs that create variables itself.

Take the source code for [](libs/arrays.md#a_filter)

```jiv
kwenza [frozen] *a_filter(arr, F~predicate(element#, i#, arr#)) ->
    sif (typeOf(arr) != "array") ?> cima <== "a_filter() only works on arrays"!
    sif (typeOf(predicate) != "function") ?> cima <== "a_filter()'s second argument must be a function"!
    maak empty <-|!
    colonize (i <- 0 <| i < arr~ <| +) ->
        maak element <- arr[i]!
        sif (F~~predicate;) ?> empty <- arrLit(empty:::, element)!
    <~
    khutla empty!
<~
```


#### Optional Arguments

In the case where you need certain arguments to be optional, stolen straight from typescript, all you gotta do is suffix the parameter name with `?` then it will not be required when calling the function.

```jiv
kwenza function(param?) ->
    khuluma(param?)!       @ When a parameter is optional and it is not given,
                           @ It will be set to the type idk
<~

function()! @ prints true
function(10)! @ prints false
```

> [!WARNING]
> When a parameter is required, it CANNOT be set to [idk](#idk) or be empty in the parameters list of the function call. That's the whole point of a required parameter, that it is a value.

#### Variadic Arguments

Otherwise, known as rest parameters or varargs in other places, allows you to pass in any amount of arguments to a function, and have them all be stored in an array.

To define a variadic parameter, prefix the parameter name with `<-` (No space in between)

```jiv
kwenza function(<-param1) ->
    khuluma(param1)! @ prints the array of all arguments passed in.
<~
```

In Jaiva though, you can't have any other parameters before or after the variadic parameter. You either have optional and required parameters or a single variadic parameter.

Since a variadic parameter can take in any amount of arguments, it can also take in 0 arguments too.

```jiv
function()! @ prints an empty array
maak a <- 10!
function(10, 20, "string", aowa, a)! @ prints [10, 20, "string", false, 10]
```


#### Default Arguments

If you'd like to set a value to a parameter when it isn't given, you can use your normal [Assignment](#assignment-operators)
syntax, to denote a default parameter

```jiv

kwenza fibonacci(max, a <- 0, b <- 1) ->
    sif (a > max) ?> khutla!
    khuluma(a)!
    fibonacci(max, b, a + b)!
<~

@ You can call
fibonacci(5, 0, 1)!

@ But thats also the same as
fibonacci(5)!

@ Both output
@ 0 1 1 2 3 5
```

The value, can be any singular value such as:
- ternary
- lambda
- snippet string
- string/int/long/double/boolean
- An unresolved reference (Forward referencing) (It is only evaluated when the function is called. See [Scopes](#scopes))

```jiv
kwenza greet(name <- existing) ->
    khuluma(>-"Hello %<name>%!")!
<~
maak existing <- "Bob!"!
greet()!

@ Hello Bob!!
```

However keep these in mind:
- Defualt Parameters are optional (by nature)
- You can append the `F~` sigil before the param name for normal errors if not given function input.
- Writing `param <- idk` is identical to just `param?`. Neither is special, but `param?` is shorter.
- Default parameters can have [Modifiers](#modifiers)
- Passing [idk](#idk) to a default parameter, will prefer it's default value.
    ```jiv
      kwenza another(param <- 10) ->
          khuluma(param)!
      <~
      
      another()! @ Prints 10
      another(idk)! @ Prints 10
      another(100)! @ Prints 100
   ```
- You can't mix [Synthetic Arguments](#synthetic-arguments) with default parameters.

### Multiline Functions

Since function definitions can get preeettty long, it's the ONLY construct who's arguments
can be spread across multiple lines.

where you have a function such as:

```jiv
kwenza func(a, [const] b?, F~c(\r~), [alt] g <- 100, cd) ->
    @... code
<~
```

it can isntead be

```jiv
kwenza func(
    a, 
    [const] b?, 
    F~c(\r~), 
    [alt] g <- 100, 
    cd
) ->
    @... code
<~
```

With some VERY specific caveats:

1. The header of the definition `kwenza name(` and the footer `) ->` have to both be together. They cannot
   be separated across lines.
2. The tokenizer, (if you forget a comma) will just simply add a space
    ```jiv
       kwenza f(
           a
           b
       ) ->
           @ ...
       <~
       
       @ Is actually just
       
       kwenza f(a b) ->
           @ ....
       <~
    ```
3. Line numbers for parameters are always the very first line the parameter starts, not where it's name is.
    ```jiv
       kwenza f(
           [const, hot, lol]
           b
       ) ->
           @ ...
       <~
       
       @ The line number of parameter b, is line 2 and not 3.
    ```
4. While you can have like multiple arguments in the same line, I'd rather not. What was the point
    of me making it multi line if you gon do that dawg?

### Lambdas

Using

```jaiva
f~(<param>) : (return value)
```

where `<param>` is your basic jaiva parameter. Can be required, optional, var args, another function?? anything.

and `(return value)` is an atomic value, so that's your number, string, variable, function call, another lambda. All good.

Lambdas, are strictly single line and have to return something within that single line (Without the `khutla` keyword)

Also. Yes. Creating a lambda, preserves the [Scope](#scopes) it was created in, allowing for functional paradigms like currying and closures.

e.g.

```jaiva
maak add <- f~(a) : f~(b) : a + b!

khuluma(add(1)(4))! @ prints 5
```

And now functions which take in simple functions, can be reduced to a single line

e.g.

```jaiva
tsea "jaiva/arrays"!

a_reduce(arr, f~(a, b) : a << b)!
```

A lambda, is no different to a function at all. Parameters are defined the same way, and it's called the same way too.
Don't believe me? The token [TLambda](/core/src/main/java/com/jaiva/tokenizer/tokens/specific/TLambda.java)
extends the token [TFunction](/core/src/main/java/com/jaiva/tokenizer/tokens/specific/TFunction.java) and within the interpreter,
the class [Lambda](/core/src/main/java/com/jaiva/interpreter/symbol/Lambda.java) extends the class
[BaseFunction](/core/src/main/java/com/jaiva/interpreter/symbol/BaseFunction.java)

### Argument Extensions

Since `()` and `[]` in jaiva have to be on the same line, problems arise when you are passing multiple arguments into a function.

For instance, take `a_apply` from `jaiva/arrays` which applies the given functions to an array:

```jaiva
tsea "jaiva/arrays"!

@ A very messy array
maak myArr <-| 10, 49, f~() : 2, "whats up", yebo, idk, arrLit(10), 81! 

maak out <- a_apply(myArr, f~(arr) : a_forEach(arr, khuluma), f~(arr) : a_map(arr, f~(el) : typeOf(el) = "function" => el() however el), f~(arr) : a_filter(arr, f~(el) : (el?)' )!
```

I can barely even read that!

To fix this, we can use syntax which allows you to extend a function call's arguments
into multiple lines (uses `|>`)

```jaiva
tsea "jaiva/arrays"!

@ A very messy array
maak myArr <-| 10, 49, f~() : 2, "whats up", yebo, idk, arrLit(10), 81! 

maak out <- a_apply(myArr)!
    |> f~(arr) : a_forEach(arr, khuluma)!
    |> f~(arr) : a_map(arr, f~(el) : typeOf(el) = "function" => el() however el)!
    |> f~(arr) : a_filter(arr, f~(el) : (el?)')!
```

which is functionally equivalent to calling the called function with all the values in `|>` appended to the call as independent arguments.

So it is literally just a way to split the argument list into multiple lines.

> [!NOTE]
> The statement itself still has to close it's brace and have `!` at the end. As in:
```diff
- WRONG
func(
    |> arg
    |> arg, arg2)!

+ CORRECT
func()!
|> arg!
|> (arg, arg2)!
```

This does come in handy for functional style usage but this is purely for making arguments readable, for exmaple
take `f_new` function from `jaiva/file`, which takes in conceptually `f_new(filePath, [content], canRead?, canWrite?, canExecute?)`

You can write the entire call in a single line

```jaiva
tsea "jaiva/file/api"!
f_new("C:/Users/PrivateLol/data.csv", arrLit("some,random,text,here","1,2,6,3","10,5,1,6"), true, true, true)!
```

or you can use argument extension to either pass one or multiple arguments at once vertically
```jaiva
f_new()!
    |> "C:/Users/PrivateLol/data.csv"!
    |> arrLit("some,random,text,here","1,2,6,3","10,5,1,6")! @ Passes a single array as the second parameter
    |> (true, true, true)! @ Passes true into the third, fourth and fifth slot.
```

id document more but come on man go test urself

#### Where?

The main rule is that an argument extension can be applied to a function call
or any construct which has a function call as it's _*right most value*_

All of these are valid:
```jaiva
func()! @ generic fucntion call
|> "a"!

(f~(a) : khuluma(a))()! @ IIFE (same case as above technically.)
|> "a"!

maak var <- func()! @ variable assignment
|> "a"!

var <- func()! @ Variable reassignment.
|> "b"!

khutla func()! @ Function return
|> "g"!

cima <== func()! @ Throw
|> "g"!

sif (var = "b") ?> func()! @ Shorthand if
|> "g"!

@ And then any expression who's right most value is a function call.
maak z <- sin(90) + func(9)!
|> true!
```

#### Repeated Groups

One thing argument extensions have over normal function calls is you can reduce
multiple of the same parameter into a simple repeated addition.

E.g. I have
```jaiva
maak a <- hello("hi", "lol", "hi", "lol", "hi", "lol")!
```

you could go
```jaiva
maak a <- hello()!
    |> ("hi", "lol", "hi", "lol", "hi", "lol")!
```

or otherwise
```jaiva
maak a <- hello()!
    |> ("hi", "lol")!
    |> ("hi", "lol")!
    |> ( "hi", "lol")!
```

or expand it to single args which works its the exact same. but this pattern can be reduced to:

```jaiva
maak a <- hello()!
    |> [3] ("hi", "lol")!
```

where the number in brackets (a non negative, integer number that doesnt have to be parsed to be recognized)
represents the amoutn of times the group will repeat in the function call.

### Continuous Functions

These are special types of functions which provide a closure over resources.

They are so special, they get their own documentation in [Continuous Functions](Continuous-Functions.md)

However here is an example reading some input file.

```jaiva

tsea "jaiva/file/bytes"!
tsea "jaiva/continuous!"
tsea "jaiva/types/numbers"!

@ If the file contains a UTF8 string then a 255 byte value

maak conf <- f_creader("C:\Users\Wow\myFile.jib")!
@ Get the read function
maak read <- conf(C_READ)!
maak collect <-|!

@ While the EOF function returns false, meaning we haven't reached the end of the file
nikhil (conf(C_EOF)()') ->
    @ Read 1 byte
    maak byte <- read(R_BYTE)!
    @ Shorthand ifs that execute the statement if the condition is true
    sif (byte?) ?> nevermind!
    sif (byte != 255) ?> collect <- arrLit(collect:::, byte)!
<~
@ Close the stream and free resources
conf(C_CLOSE)()!
@ Print the resulting UTF-8 String by expanding the byte array into individual aprameters into
@ t_strFromByteArr function provided by "jaiva/types/numbers"
khuluma(t_strFromByteArr(collect:::))!
```

However this isn't specifically for file input, theres a whole working TCP example in [the resources folder](../core/src/test/resources/tcp)

Here's a little snippet: (similar file except this is apart of [tcp_handshake's documentation example](libs/net-tcp.md#tcp_handshake))

```jaiva
tsea "jaiva/continuous"!
tsea "jaiva/net"!
tsea "jaiva/threads"!
tsea "jaiva/types/numbers"!

@* Send a packet through.
@* p        $> con <- F~any The connection function
@* p        $> msg <- string The message to send
kwenza sendPacket(con, msg) ->
	maak bArr <- t_strToByteArr(msg)!
	con(C_WRITE)(NET_W_INT, bArr~)!
	con(C_WRITE)(NET_W_BYTEBUFF, bArr)!
	con(C_FLUSH)()!
<~

@* Reads an input tcp packet
@* p        $> con <- F~any The connection function
@* rets     $> A String.
@* devn     $> This function essentially reads first an integer, then reads the next bytes of that
@*          $> integer length expecting it as a UTF-8 String.
kwenza readPacket(con) ->
	maak msgLen <- con(C_READ)(NET_R_INT)!
	maak pl <- con(C_READ)(NET_RU_BYTEBUFF, msgLen)!
	@ Using NET_R_BYTEBUFF will only read whats available!
	khutla t_strFromByteArr(pl:::)!
<~

@* Client function. Its the client itself.
@* p        $> con <- F~any The connection function
@* p        $> conAddress <- string The connection address
@* p        $> conPort <- string The connection port
@* p        $> close <- F~any close function which closes
@*          $> this side of the socket when called.
kwenza client(F~con, conAddress, conPort, F~close) ->
    maak conn_eof <- con(C_EOF)! @ EOF function to set calback and check
    maak conn_closed <- con(C_CLOSED)! @ Same thing as EOF
    @ Handle errs
    kwenza erHandler(_, _2, type) ->
        @ we have conId and conAddress already.
        maak identifier <- >-"Server on %<conAddress>%"!

        @ If its SELF, then this side was the one that closed via invoking the close() function
        if (type != "SELF") ->
            @ if i ever introduce a switch, itd naturally replace this.
            sif (type = "CONNECTION") ?> khuluma(>-"%<identifier>% was closed.")!
            sif (type = "ERR") ?> khuluma(>-"%<identifier>% crashe d suddenly!")!
            sif (type = "INPUT") ?> khuluma(>-"%<identifier>% closed it's input stream!")!
            sif (type = "OUTPUT") ?> khuluma(>-"%<identifier>% closed it's output stream!")!
        <~

	    close()! @ might as well close if this was invoked.
    <~

    conn_closed(erHandler)!
    conn_eof()! @ Rather use argument extensions here since its a long lambda.
        |> f~(_, _2) : khuluma("EOF was reached while reading.... oh no.")!

    zama zama ->
        @ read first packet
        maak greet <- readPacket(con)!
        khuluma(>-"Received from server %<greet>%")!
        khuluma()!

        @ and ig do other stuff. Maybe listen to the console's systme in so we can
        @ send to server

        nikhil ((conn_closed() || conn_eof())') ->
            khuluma("Send to server: ", true)!
            maak out <- mamela()! @ listen to da input blocking.
            sif (out = "exit" || out~ = 0) ?> voetsek!
            sendPacket(con, out)!
            khuluma()!
        <~
	<~ chaai ->
        @ if the connection closed, then this is a false alarm.
        @ EOF is supposed to
        sif (conn_closed() || conn_eof()) ?> khutla idk!
	    khuluma(>-"Connection to %<conAddress>% fucking died...: %<error>%")!

	<~
	khuluma(>-"Closing communication with %<conAddress>%")!

	@ tcp_handshake provides a convenience for this
    @ con(C_CLOSE)()!
	@ with the close parameter.
	close()!
<~

zama zama ->
    @ could use "localhost" but im testing whether this does return 10.0.0.17
	tcp_handshake(net_localIpv4(), 5050, client)!
<~ chaai ->
	khuluma(>-"Couldn't connect to server or some other error. %<error>%")!
<~
```

### Function Links

Function links are pretty odd. But essentially think of it as a poor man's overload.

Say we have these 2 functions

```jaiva
kwenza handleJson(jsonInput) ->
    
    @ if the input is weird throw
    cima <== "Not JSON"!
    @ ...
<~
kwenza handleYaml(yamlInput) ->
    @ if the input is weird throw
    cima <== "Not YAML"!
    @ ...
<~
```

And you want to unify them you can use function links, which uses either the `||` or `&&` operator
to create a function which will:
- Attempt either one of the functions (Will attempt the one that matches the given input args)
- (Depdending on the operator) May fallback to the other if one fails

```jiv
maak link <- handleJson || handleYaml!
maak link2 <- handleJson && handleYaml!

link("uses: actions/setup-java@v6")!
link2("uses: actions/setup-java@v6")!
```

The difference being
- `link` will try to run the first pick, and if **any** error occurs, it will try the other one.
- `link2` will try to run the first pick, and only if too little or too many parameters were given will try the other.

hence in this case, `link` works by consuming the error produced by `handleJson` and `link2` will fail
and show the error that `handleJson` would've shown.

In the case of multiple links, The operators are **_left-associate_** and a function link
itself is defined as var args so it doesn't have as much precedence as another function
with more arguments.

e.g.

```jiv
kwenza ref1(a, b) ->
    khutla a + b!
<~

kwenza ref2(a, b, c) ->
    khutla a * b * c!
<~

kwenza ref3(a, b, c, d?) ->
    sif (typeOf(d) = "function") ?> cima <== "I dont want a function!"!
    khutla a + b / c + d? => 0 however d!
<~

kwenza ref4(a, b, c, F~d) ->
    khutla d(a, b) + c^2!
<~

maak ref <- ref1 || ref2 || ref3 || ref4!
@ This is identical to the commented out definition
@ maak ref <- ((ref1 || ref2) || ref3 ) || ref4!

khuluma(ref(1, 2))!                         @ Call 1 - 3
khuluma(ref(1, 2, 3))!                      @ Call 2 - 6
khuluma(ref(1, 2, 3, 4))!                   @ Call 3 - 4
khuluma(ref(1, 2, 3, f~(a, b) : a * b))!    @ Call 4 - 11

khuluma(ref)!

@ outputs the linked function which shows as either an intersection or union between 2 other functions.
@ F~f-linked(<-args?) -> (F~f-linked(<-args?) -> (F~f-linked(<-args?) -> (F~ref1(a, b) ∪ F~ref2(a, b, c)) ∪ F~ref3(a, b, c, d?)) ∪ F~ref4(a, b, c, F~d))
```

If we single out `Call 4`
- The function link sees `a function with var args (the inner function link)` `||` `ref4`
- `ref4` matches the exact input amount given, and hence will be preferred
- `ref4` runs to succession and hence returns.

You can change the ordering via grouping yourself. But man thats up to you
at that point.

## Reassignment

```jiv
maak a <- 20!

a <- 10!
a <- "string"!

@ you can assign any value. doesnt matter.

@ Same for functions.

kwenza func() ->
    idk!
<~

func <- 10!

func()! @ Fails as func is now the value 10 and not a function anymore.
```

However, most symbols are what's called **frozen** (or constant)
where they cannot be edited after being defined. You usually encounter this when you
try reassign a library symbol (provided the library was competent to freeze the symbols)
or by using [Modifiers](#modifiers)

### Swapping

Instead of writing thing such as:

```jiv

maak a <- 10!
maak b <- "f"!

maak temp <- a!
a <- b!
b <- temp!

@ a and b are now swapped.
```

you can use the swap syntax which does it in one singular line. using `<=>`

```jiv

maak a <- 10!
maak b <- "f"!

a <=> b!

@ a and b are now swapped.
```

This does also work fine for any different type including functions. It works the exact same as writing
the entire reassignment yourself, which respects whether a symbol is [frozen](#modifiers) or not.

```jiv
maak name <- "My name"!

kwenza p() ->
    khutla 2934L!
<~

khuluma(name)!
khuluma(p)!
khuluma(p())!

name <=> p!
khuluma("swapped!")!

khuluma(name)!
khuluma(p)!
khuluma(name())!

@ Output:
{
My name
F~p()
2934
swapped!
F~p()
My name
2934
}
```

### Variable Reassignment Quirk

See variables don't really work as you'd expect...

In Jaiva, a variable actually holds both a scalar and array slot simultaneously, and by default
it always prefers the scalar slot.

Hence
```jiv
maak a <- 1!
a <- arrLit(1, 3, 4)!
khuluma(a)! @ Prints 1. What the fuck???
```

This can be solved by using the [`[alt]` modifier](#modifiers), don't ask my what it does internally
just know it works.
```jiv
maak [alt] a <- 1!
a <- arrLit(1, 3, 4)!
khuluma(a)! @ Prints [1, 3, 4]
```

## Export Syntax

All symbols follow the exact same export syntax. By adding `*` before it's name and that it lol

Imagine needing entire keywords for this

```jiv
maak *z <- 1!
maak r <- 1!

kwenza *func() ->
    khutla 1!
<~
kwenza func2() ->
    khutla 1!
<~
```

In this case if you [Import this](#tsea-import-and-exporting-files), you only get
`z` and `func`

## Modifiers

Assuming you've read and understood Variable and Function definitions, modifiers are
special definition-time "properties" of a symbol. They are usually in a `[]` list before
the name of a variable or function.

```jiv
maak [frozen] x <- 10! @ Now x cannot be edited.

kwenza [frozen] function() -> @ And now function cannot be edited.
    khuluma("hello world.")! 
<~

kwenza func([const] param) -> @ Function parameter with modifier
    idk!
<~
```

To be absolutely clear, you can put whatever your heart desires as a modifier,
as long as it does not contain:
- any brace of any kind. (`{}` comments and `[]` or `()` structural)
- Jaiva block arrows (`->` or `<~`)
- The `$` character for escaping (everything is treated as a string except nothing can be escaped.)
- The `!` character for ending a line

(Spaces/Commas in double quotes stay intact)

```jiv

maak [proxy="./path" const] variable <- 10e2!
kwenza [middleware="auth, verify, log"] myFunc() ->
    khutla idk!
<~

@ really anything



```

> For a table of function parameter typings and where to put the modifier,
> it's always first.
> 
> | Function Parameter Example     | Example with modifier |
> |--------------------------------|-----------------------|
> | `param` (normal)               | `[mod] param`         |
> | `<-param` (var args)           | `[mod] <-param`       |
> | `param?` (optional)            | `[mod] param?`        |
> | `F~param` (`F~` or `V~` sigil) | `[mod] F~param`       |
> | `V~param?` (combination)       | `[mod] V~param?`      |

It can either be a comma separated list, or space separated (braces are compulsory)
however if a comma is present it will use that. Allowing input with spaces

> [!NOTE]
> The tokenizer and interpreter dont enforce that you have to put a real
> legit modifier, so you cna put whatever the fuck you want. If you accidentlaly mispell
> a real modifier? tough luck man.


```jiv
maak [example mod mod2] y <- 2! @ "example" "mod" and "mod2"
maak [example mod, mod2] x <- 10! @ "example mod" and "mod2"
```

Jaiva provides a small set of modifiers, currently some are a no-op but will have
the necessary documentation in due time.

Some modifiers cannot be paired with others (mutually exclusive)

| Modifier   | Aliases                  | Modifier Semantics                                                                          | Mutually Exclusive To |
|------------|--------------------------|---------------------------------------------------------------------------------------------|-----------------------|
| `"frozen"` | `"const" "constant" "f"` | Freezes the symbol at creation time meaning it cannot be reassigned.                        | `"alt"`               |
| `"meta"`   | `"metadata"`             | Marks the symbol as metadata, implying it serves tooling purposes only and shouldnt be used |                       |
| `"alt"`    | `"alternate""`           | Allows for a variable to alternate the preferred slot to store on demand                    | `"frozen"`            |

> [!NOTE]
> A host app might provide more modifier definitions unique to it's runs of Jaiva.

You need only put the modifier name or alias, putting both will issue a warning from da
interpreter.


### Adding Modifiers To Existing Symbols

it is allowed with the following syntax:

```jiv
maak a <- 10! @ Say we define a to be 10!
[const] a <- a! @ This adds the const modifier to a, and sets it to itself.
```

_however_ it does change the semantics of reassignment a bit.

It is encouraged to read through [Reassignment](#reassignment) first

Because the thing is, adding modifiers does not add to the original reference
but instead supplies you with a **_clone/copy_** of the original value with the new modifiers
applied.

An example is as follows:

**Normal**
> ```jiv
> maak x <- 10!
> if (true;) ->
>   x <- 12!
>   khuluma(x)! @ Prints 12.
> <~
> khuluma(x)! @ Prints 12.
> ```


**With Modifier Copying Semantics**
> ```jiv
> maak x <- 10!
> if (true;) ->
>   [const] x <- 12!
>   khuluma(x)! @ Prints 12.
> <~
> khuluma(x)! @ Prints 10.
> ```

This is such that a child scope doesn't add a modifier that persists outside of it's own
scope.

> _But then how can we access the earlier symbol if it has the same name?_

This is simply the exact same syntax as [Shadowing](#shadowing)

> ```jiv
> maak x <- 10!
> if (true;) ->
>   [const] x <- 12!
>   khuluma(x)! @ Prints 12.
>   khuluma(\x)! @ Prints 10.
> <~
> khuluma(x)! @ Prints 10.
> ```

And a more complex example

```jiv
kwenza funcz([p] a) ->
    a <- 10!
    [cor] a <- f~() : 6!
    [cow] a <- aowa!
    khuluma(a)!      @ false
    khuluma(\a())!   @ 6
    khuluma(\\a)!    @ 10
<~
funcz(17)!
```

# If Statements

For if statements, `if` is the keyword, and `mara` is the else statement.

## Basic If

```jiv
if (condition) ->
    @ block to execute.
<~
```

```jiv
maak variable <- 10!
if (variable != 100) ->
    khuluma("Variable isn't 100")!
<~
```

## mara (else)

```jiv
if (condition) ->
    @ block to execute
<~ mara ->
    @ block to execute if the condition is false
<~
```

```jiv
if (variable != 100) ->
    khuluma("Variable is not 100")!
<~ mara ->
    khuluma("It's 10")!
<~
```

> [!NOTE]
> Other languages allow you to put a variable as a the condition to check for truthiness. We don't allow that here, check it against [true](#bools) or [idk](#idk)

> [!WARNING]
> You cannot put the mara keyword underneath the end of an if block, it HAS to be on the same line as the closing `<~` symbol. This makes it easier for me lol.

## mara (else) with if

```jiv
if (condition) ->
    @ block to execute
<~ mara if (condition) ->
    @ another block.
<~
```

```jiv
maak variable <- 10!
if (variable != 100) ->
    khuluma("Variable is not 100")!
<~ mara if (variable = 10) ->
    khuluma("Variable is 10")!
<~
```

You can chain as many mara if statements as you want, but this is not recommended. (It makes the code hard to read, and this language is already hard enough to read)

You can also nest if statements. because why not.

> [!WARNING]
> You can use a normal `mara` block along with other `mara if` blocks. However the `mara` block must be the LAST block of the entire if chain.

## Ternary Ifs

This is your shorthand one line if statement that returns a value too.

This is the syntax

```jiv
(condition) => (expression1) however (expression2)
```

Where if `(condition)` returns true, it returns `(expression1)` **_however_** if not, return `(expression2)`.

**(With or without braces)**

(Yes including the `however` keyword)

So you can do things like

```jiv
maak control!
@* braces are added to make it more readable, you don't need them
maak a <- (control? => idk however 0xFFFF)!
```

Where if the variable `control` is [idk](#idk) , thne variable `a` will be set to idk too. Otherwise, it will be set to the integer `0xFFFF`

And you can chain them

```jiv
maak input <- mamela("enter a number")! @ Waits for number input fom the console.

kwenza clamp(number, min, max) ->
    khutla (number > max => max however (number < min => min however number))!
<~

khuluma(clamp(input, 0, 50))!
```

Here we define a function `clamp` which will... clamp, what'd you think, the given number to the given minimum value and maximum value.

> [!NOTE]
> While it's not required to have braces around the expressions or condition. Just have them you maniac.

> [!WARNING]
> You cant have ternaries on new lines, they hve to be in the sam eline if you chain them unfortunately

## Shorthand Ifs

Believe me when i tell you it gets tiring to write a single conditional everytime.
e.g.
```jaiva
if (value != z && (s << 2 == r~)) ->
    value <- z!
<~
```

That's 3 whole lines. `s`horthand `if`s however, or `sif`s, collpase this into a single line!

```jaiva
sif (value != z && (s << 2 == r~)) ?> value <- z!
```

Where:

```jaiva
sif (CONDITION) ?> (STATEMENT)!
```

is exactly the same as writing
```jaiva
if (CONDITION) ->
    (STATEMENT)!
<~
```

> [!NOTE]
> This only works for single statement blocks, and only works for a singular `if`, it doesn't
> have a `mara if` or `mara` counterpart.

> [!NOTE]
> Where this differs from [Ternaries](#ternary-ifs) is that, a ternary is used to output a
> **_value_** with both a `true` case and a `false` case. A Shorthand-If however, is purely
> used to execute a **_statement_** only if, the condition is `true`

# Cav Statements

Think of them like, dispatch on value, (similar to a switch in other
languages, but you'll quickly see why it is not a switch).

## Basic Shape

The normal version has the format of

```jiv
cav (x) ->
    when 10 ==> khuluma("It's 10")!
<~
```

where, the print will only print if `x = 10`. This comes helpful for shortening things such as

> [!NOTE]
> The input doesnt have to particularly be a reference. It can be any expression or anything
> really. For the sake of simplicity's sake, all my examples will use a reference.

```jiv
sif (x = 1) ?> khuluma("x is 1")!
sif (x = 10) ?> khuluma("x is 10")!
sif (x = 100) ?> khuluma("x is 100")!

@ Into

cav (x) ->
    when 1      ==> khuluma("x is 1")!
    when 10     ==> khuluma("x is 10")!
    when 100    ==> khuluma("x is 100")!
<~
```

If you want to match multiple cases to one input, you can seprate them via a comma

```jiv
cav (x) ->
    when 1, 3, 5, 7, 9 ==> khuluma("x is a pretty small odd number.")!
<~
```

This is a normal block, meaning you can do whatever the hell you wish inside

```jiv
cav (x) ->
    kwenza func() ->
        khutla 100!
    <~
    
    when func() ==> khuluma("its pretty equal to the output of func")!
    
    x <- 1!
    
    when x ==> khuluma("x is x, this will always pass lol")!
<~
```

And finally, you can use `however` keyword with no input, to always match. It isn't particularly
special as it is just a always true case, but it becomes useful later

```jiv
cav (x) ->
    when 10 ==> khuluma("10")!
    when 11 ==> khuluma("11")!
    however ==> khuluma("i dont know")!
<~
```

## Equality

The `==>` operator denotes that, the given input to the `cav` statement, has to be **equal** to 
any one of the given input cases.

The use of 2 other operators can change this semantic

`'=>` operator denotes that, if the input is **NOT equal** to any one of the given input cases, the
case matches.

```jiv
cav (x) ->
    when 10, 4    '=> khuluma("x is NOT 10 OR 4.")!
<~
```

`~=>` operator denotes that, if the input's **length** is equal to any of the given input cases,
the case matches. (Only works if, the cav input is an array or string, and the case input resolves
to an integer or long).

```jiv
cav ("Hello World!") ->
    when 11, 12 ~=> khuluma("Hello World is 11 characters long (I've chosen to ignore the exclamation mark if its there. otherwise 12.)")!
<~
```

> [!NOTE]
> When using the `however` case, it always uses `==>` operator.

## Short-Circuiting

All the above examples, continue to execute code even after a case matches.

To immediately exit the block after the case matches, you can append `*` at the end
of the `==>`/`'=>`/`~=>` operator.

```jiv
cav (x) ->
    when 1 ==>* khuluma("x is 1")!
    when 4 ==>* khuluma("x is 4")!
    however ==>* khuluma("x is x")!
<~

@ If x = 1, it prints "x is 1" and does not attempt anything else.
```

The semantics of equality are the same, just with `*` appended for short-circuiting or not.

## Value Producing

Most use cases actually require you to pass a value. 

In that case you can use the **value producing** version, which has the syntax

```jiv
cav (x <| maak r <- $_cav) ->
    when 10 ==>* x + 10 / 2!
    when 12 ==>* x % 2!
    however ==>* 10!
<~
```

Where: 
- The second argument, is a statement that is to be executed **the moment the cav block finishes**
- The arguments are separated by `<|`
- The replacement string for where the value must go should be called `$_cav`
- All cases produce a value.

Let's look at this example:

> [!NOTE]
> This example contains [Snippet Strings](#snippet-strings)

```jiv
if (type != "SELF") ->
    sif (type = "CONNECTION") ?> khuluma(>-"%<identifier>% closed gracefully.")!
    sif (type = "ERR") ?> khuluma(>-"%<identifier>% crashed suddenly!")!
    sif (type = "INPUT") ?> khuluma(>-"%<identifier>% closed it's input stream!")!
    sif (type = "OUTPUT") ?> khuluma(>-"%<identifier>% closed it's output stream!")!
<~
```

It's not wrong, but the `khuluma` call is called 4 different times with almost the same input.

We can instead use a `cav` statement, which instead **produces a value** instead of
executing a statement

```jiv
if (type != "SELF") ->
    cav (type <| khuluma(>-"%<identifier>% %<$_cav>%") ) ->
        when "CONNECTION"   ==>* "closed gracefully."!
        when "ERR"          ==>* "crashed suddenly!"!
        when "INPUT"        ==>* "closed it's input stream!"!
        when "OUTPUT"       ==>* "closed its output stream!"!
        however             ==>* >-"closed! (Unhandled case: %<type>%)"!
    <~
<~
```

Where all the common logic is now abstracted into the actual call and the differences are in
the cav statement itself.

Not only that, the however also provides a default, unhandled case. (Provided none of the other
cases short-circuited.)

> [!NOTE]
> You can also use non short-circuiting cases, my examples use them because that's what I
> personally prefer. It doesn't feel as wasteful as checking everything.


# Loops

## Nikhil loops (while loops)

Shoutout to Nikhil for this one. (He begged me to add while loops.)

[Twitter](https://x.com/NikhilLala11)
[Instagram](https://www.instagram.com/_nikhil1707_/) <br>
YouTube @nikhil17 (probably idk) <br>
Discord @Nikx17 <br>

```jiv
nikhil (condition) ->
    @ block to execute
<~
```

Where

> `condition` is the condition to check for the loop to continue. This is a boolean expression.

## Colonize loops (for loops)

This ones a bit weird.

```jiv
colonize ((variable init) <| (condition) <| (increment)) ->
    @ block to execute
<~
```

Where

> `variable init` is the variable to use in the for loop, and the initial value.

> `condition` is the condition to check for the loop to continue. This is a boolean expression.

> `increment` is the increment to use for the loop. This can be a `+` or a `-` sign or an expression or function call or even just a value

> and the `<|` is the separator between the three parts of the for loop.

```jiv
colonize (i <- 0 <| i <= 10 <| +) ->
    khuluma(i)! @ 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10
<~
```

```jiv
colonize (i <- 1 <| i <= 10 <| (f~(z) : i % 2 = 1 => 2 * z however z + 1)(i) ) ->
    khuluma(i)! @ 1, 2, 3, 6,  7
<~
```

### colonize with (for each)

```jiv
colonize ((variable name) with (array)) ->
    @ block
<~
```

Where

> `variable name` is the variable to use in the for loop, and the initial value.

> `array` is the array to loop through.

```jiv
colonize (word with reservedKeywords) ->
    khuluma(word)! @ prints all the reserved keywords
<~
```

## Control flow

For all loops, to forcefully exit a loop, use the `voetsek` keyword.

```jiv
nikhil (a = 10) ->
    khuluma(a)! @ 10
    voetsek! @ this will break out of the loop, stopping it.
<~
```

To skip to the next iteration of a loop, use the `nevermind` keyword.

```jiv
colonize (i <- 0 <| i <= 10 <| +) ->
    @ this will skip the rest of the loop and go to the next iteration.
    sif (i = 5) ?> nevermind!
    khuluma(i)! @ 0, 1, 2, 3, 4, 6, 7, 8, 9, 10
<~
```

# Error handling

Jaiva has error handling and throwing! This is done using 2 constructs.

## Throw an error

Use the `cima` keyword follwed by the `<==` operator, then followed by the error message.

`<==` is the assignment operator for errors. Literally not used anywhere else but for this.

```jiv
cima <== (error message)!
```

```jiv
maak a <- 10!
if (a = 10) ->
    khuluma("a is 10")!
<~ mara ->
    cima <== "a is not 10"! @ this will throw an error.
<~
```

## zama zama (try) chaai (catch) block

The `zama zama` keyword (both, one `zama` won't work.) is used to define a try block, and the `chaai` keyword is used to define a catch block.

The `chaai` block is executed if an error is thrown in the `zama zama` block.

> [!NOTE]
> When in a chaai block, you have access to a special variable called

> [!WARNING]
> You cannot have a `zama zama` block without a `chaai` block. This is a design choice, and it makes sense.

> [!WARNING]
> You cannot put the `chaai` keyword underneath the end of a `zama zama` block, it HAS to be on the same line as the closing `<~` symbol. This makes it easier for me lol.

There is no finally equivalent. Goodluck Soldier.

```jiv
zama zama ->
    @ block of code to try
<~ chaai ->
    @ block of code to execute if an error is thrown
<~
```

```jiv
zama zama ->
    khuluma(true + 1)!
<~ chaai ->
    khuluma(error)!
<~
```

### Error variable

When in a `chaai` block, Jaiva gives you access to a variable named 
`"error"` which holds the error that ocurred in string form however 
if there already is a variable named error, it will be shadowed and 
can be accessed via [Shadowing Syntax](#shadowing)

```jiv
zama zama ->
    khuluma(idk - 1)! @ throws error
<~ chaai ->
    zama zama ->
        khuluma("an error bruh" - idk)! @ another error
    <~ chaai ->
        khuluma(\error)!     @ This is the (idk - 1) error
        khuluma(error)!    @ This is this context's error (So the ("an error bruh" - idk) error)
    <~
<~
```

# Scopes

Everytime you open a block, you create a new scope. This means that any variables or functions you define in that block are not accessible outside of that block.

```jiv
maak a <- 10!
maak b <- 20!
maak c <- 30!

if (a = 10) ->
    maak d <- 40!
    khuluma(d)! @ 40
    kwenza addition(param1, param2) ->
        khuluma(param1 + param2 + r)!
    <~
    maak r <- 10!
    addition(10, 30)!   @ Will work. by the time the function is called
                        @ r is available in it's parent's scope.
<~ mara ->
    khuluma(d)! @ This will error, because d isn't defined in this scope.
    khuluma(a)! @ 10. This works because a is defined in the global scope.
<~

addition(10, 20)! @ Will also error, because addition() is not defined in this scope.
```

When a new Jaiva file is run, the global scope is created. This is the outermost scope, and any variables or functions defined here are accessible from any other scope.

When a block is opened, a new scope is created. This new scope has access to all variables and functions defined in its parent scope, but not vice versa.

When a block is closed, the scope is destroyed, and any variables or functions defined in that scope are no longer accessible.

This scoping mechanism allows for encapsulation and prevents naming conflicts between variables and functions defined in different scopes.

The only exception to the conventional scoping rules are [Lambas](#lambdas) which preserve the scope they were created in,
and also [Adding Modifiers to Symbols](#adding-modifiers-to-existing-symbols)

What makes scoping a vital is that, all Jaiva Errors, throw scope traces, not call traces (because yes.)

Meaning you see the entire execution scope from where the error was raised up until the `global` scope.

Example:
```jiv
maak a <- 10!
maak d!
if (d?) ->
    kwenza func(l, b?) ->
        cima <== "Will always throw."!
    <~
    khuluma(func(a, d))!
<~
```

will throw

```text
[line 5] Ight. Stopped program. Reason: Will always throw.
 (file: C:\...\file.jiv)		 [TFunction 4] : F~func() 
	-> (file: C:\...\file.jiv)	 [TIfStatement 3] 
	-> global
```

Where the line number of the error is, in the error obviously, but each line of a new scope is
literally the scope parent chain up until global. Notice for functions it doesn't point
to where the function was invoked, but instead the function's definition line.

## Shadowing

When defining symbols which shadow others, like a function parameter,
the older symbols can be accessed via symbol lineage syntax.

e.g.

```jiv

maak x <- 10!

kwenza func(x) ->
    khutla x!
<~

func(20)!
```

That will print 20, as expected, but now if you append `\` before the x


```jiv

maak x <- 10!

kwenza func(x) ->
    khutla \x!
<~

func(20)!
```

It prints 10. As that's it went **once** up the linage that's available.

This is also the same for [Nested Error Handling](#error-handling)

```jiv

zama zama ->
    khutla 10! @ Errors cuz not in function
<~ chaai ->
    zama zama ->
        yo! @ Errors cuz yo is not defined in this scope.
    <~ chaai ->
        zama zama ->
            6 # "f"! @ Errors cuz you can't apply XOR to a string
        <~ chaai ->
            khuluma(error)! @ XOR error
            khuluma(\error)! @ yo error
            khuluma(\\error)! @ function return error.
        <~
    <~
<~

```

You append as many `\` as much as you want to go up. However if it's too far up you can
instead use the explicit syntax.

```jiv
@ You can say
\\\\\\\\x!
@ or rather
\8\x!
```

# Tsea (import) and exporting files

Importing isn't that bad. Here's a simple import.

Say you have "`file.jiv`" with the following code.

```jiv
maak *a <- 10! @ Pre-pend * to the variable name to mark it as a exported variable.
kwenza *addition(param1, param2) -> @ Pre-pend * to the function name to mark it as a exported function.
    khuluma(param1 + param2)!
<~

@ Note: Using the variables/functions are still normal. When using them you don't have to prepend the * to them. It's just simply a marker for the tokenizer to know that this variable/function is exported.
```

Then in your main file, you can import it like this.

```jiv
tsea "file.jiv"! @ or you can have an absolute import.
khuluma(addition(a, 1))! @ 11
```

Or if you want to import a specific variable or function, you can do this.

```jiv
tsea "file.jiv" <- addition, subtraction!
```

> [!NOTE]
> File paths are relative to the current working directory. So if you have a file in a different directory, you will have to use the full path to the file.

> [!NOTE]
> You can also import files from the standard library. Example to import the arrays files
>
> ```jiv
> tsea "jaiva/arrays"!
> ```
>
> See [Globals](Libraries.md) for a list of global variables and functions that are available to you, and others that you can import.

> [!NOTE]
> Omitting the file extension is okay, however it will default to `.jiv`

## Re-exporting Imported Symbols

By default, all imported symbols are **private** in that they
only exist in context of the current file, and are not re-exported
when importing said file.

e.g.

`file1.jiv`

```jiv
kwenza *func() ->
    khutla idk!
<~
```

`file2.jiv`

```jiv
tsea "file1.jiv"!

maak *x <- 10!
```

`file3.jiv`

```jiv
tsea "file2.jiv"!

func()! @ Will fail, as func was imported privately in file2 and isn't re-exported.
```

To re-export (any) import, use `/-/`(private, default) or `/+/`(public) syntax.


`file1.jiv`

```jiv
kwenza *func() ->
    khutla idk!
<~
```

`file2.jiv`

```jiv
tsea /+/"file1.jiv"! @ Allows the entire import to be re-exported. (public)

maak *x <- 10!
```

`file3.jiv`

```jiv
tsea "file2.jiv"!

func()! @ Works, as if importing from file1.jiv
```

This works for any import and isn't special to files, this cna also apply to libraries.

### Compounded visibility

They can also be compounded together, in the sense that you can import
some stuff privately, then others publicly. (depends on order!)


`file1.jiv`

```jiv
tsea "jaiva/math"! @ Private
tsea /+/"jaiva/math" <- m_pi! @ m_pi is public

@ This file can use anything from jaiva/math
```

`file2.jiv`

```jiv
tsea "file1.jiv"!

khuluma(m_pi)! @ Works as m_pi was re-exported publicly.
khuluma(m_tan(m_pi))! @ m_tan is not available.

@ This file can only use m_pi (and anything else file1.jiv exports)
```

## Functional Import

If you only need say a single function or value and dont want to have the entire import declaration
you can use [tseaf function](libs/globals.md#tseaf)

An example below, although view the function's documentation for more information

```jaiva
@ Lets say i need m_toDeg from math only

maak conv <- tseaf("jaiva/math", "m_toDeg")!

conv(0.5)!  @ Functions the 
            @ exact same as calling m_toDeg(0.5) as it has the function reference.
            
@ Or just call it directly.

tseaf("jaiva/math", "m_toDeg")(0.5)!
```

# Advanced Syntax

This is syntax which really should be in other sections but requires knowing alot of other stuff
in Jaiva already

## Snippet Strings

In cases where you get tired of writing long string concat expression such as

```jiv
maak name <- mamela()! @ Listens for console input
khuluma("Hello " + name + " how old are you?")!
maak age <- tseaf("jaiva/types", t_num)(mamela())! @ parse whatever input they give as a number
khuluma("Great " + name + "! You are " + age + " years old!")!
```

You can instead use snippet strings, which are slightly simialr to normal strings with a few syntax differences

```jiv
maak name <- mamela()! @ Listens for console input
khuluma(>-"Hello %<name>% how old are you?")!
maak age <- tseaf("jaiva/types", t_num)(mamela())! @ parse whatever input they give as a number
khuluma(>-"Great %<name>%! You are %<age>% years old!")!
```

Where:
- A snippet string uses normal `""` quotes, however must start with the opening prefix `>-` or else it is not treated as a snippet string.
    > [!NOTE]
    > The `>-` prefix cannot have spaces between itself and the first quote. Or it can, i cant be bothered to check
- Expressions are wrapped in `%<` and `>%` and are evaluated in the current scope.
- You cannot have nested snippet strings inside a `%<``%>` expression.
- A snippet string with no expression is treated as a normal string.
- You cannot use a normal double quote to make a string within a expression, you have to use a `` ` `` backtick

More complex example:

```jiv
khuluma(>-"%< (f~(input) : input = `lol`)(`lol2`) >% bruh")!
@ The above prints "false bruh" as "lol2" = "lol" outputs false.
```

# Arrow Syntax Table

Just a nice list since if you havent noticed, i looove arrows

| Syntax | Description                        | Documentation                                 |
|--------|------------------------------------|-----------------------------------------------|
| `>`    | Greater Than                       | [Operators](#operators)                       |
| `<`    | Less Than                          | [Operators](#operators)                       |
| `>=`   | Greater Than or Equal              | [Operators](#operators)                       |
| `<=`   | Less Than or Equal                 | [Operators](#operators)                       |
| `>>`   | right shift                        | [Operators](#operators)                       |
| `<<`   | left shift                         | [Operators](#operators)                       |
| `>x`   | right (hex) shift                  | [Operators](#operators)                       |
| `<x`   | left (hex) shit                    | [Operators](#operators)                       |
| `><`    | gamble | [Operators](#operators) |
| `<-`   | Assignment                         | [Assignment Operators](#assignment-operators) |
| `<-\|` | Array Variable Assignment          | [Assignment Operators](#assignment-operators) |
| `<==`  | Error Output Assignment            | [Assignment Operators](#assignment-operators) |
| `->`   | Block Open                         | [Blocks](#blocks)                             |
| `<~`   | Block Close                        | [Blocks](#blocks)                             |
| `$>`   | JDoc Param Separator               | [Jaiva Documentation](JDoc.md)                |
| `=>`   | Ternary Statement                  | [Ternary Ifs](#ternary-ifs)                   |
| `<\|`  | Colonize Loop Separator            | [Colonize Loops](#colonize-loops-for-loops)   |
| `\|>`  | Function Call Parameters Extension | [Argument Extensions](#argument-extensions)   |
| `?>`   | Shorthand If Statement             | [Shorthand ifs](#shorthand-ifs)               |
| `>-`   | Snippet String Start               | [Snippet Strings](#snippet-strings)           |
| `%<`   | Snippet String Expression Start    | [Snippet Strings](#snippet-strings)           |
| `>%`   | Snippet String Expression End      | [Snippet Strings](#snippet-strings)           |
| `<=>`  | Symbol Swapping                    | [Symbol Swapping](#swapping)                  | 
 | `==>` | Cav Statements | [Cav Statement](#cav-statements) | 
| `'=>` | Cav Statements | [Cav Statement](#cav-statements) | 
| `~=>` | Cav Statements | [Cav Statement](#cav-statements) | 
| `==>*` | Cav Statements | [Cav Statement](#cav-statements) | 
| `'=>*` | Cav Statements | [Cav Statement](#cav-statements) | 
| `~=>*` | Cav Statements | [Cav Statement](#cav-statements) |

damn you made it to the end?
# strings (Library)

_Working with strings man_
## Exports
This library exports the following libraries: 
## Table of Contents
| Alias | Link |
| --- | --- |
| s_split | [s_split](#s_split) |
## Functions

### s_split

This symbol can be reached by the following aliases: _`s_split`_

_**Splits a string by a given character into an array consisting of the substrings found between the given char**_


#### Definition

```jaiva
F~s_split(string, char)
```

- **_string_**  **`<-`** _**string**_
	 - _The input string to split_
- **_char_**  **`<-`** _**string**_
	 - _The character to split by, should be a string of length 1_

_**Returns:**_ **An array of substrings**

> [!NOTE]
> _This method is both quote aware ("), and brace (() and []) aware. In that a given char found in between those will be ignored._


Since Version: _7.0.0_


---

## Variables

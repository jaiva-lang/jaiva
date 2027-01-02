# v8

## Breaking

- No more error1 error2 in chaai blocks. Uses symbol lineage
- Files that imported other things from files may fail as they are now private by default
- JDoc dependency tag changed (and its JSON)

## New

- Synthetic Function Arguments
- Default Function Arguments
- Function Definition spread across multiple lines
- Symbol Lineage is now general
- Re-export visibility.
- `><` Operator.
- `cav` blocks
- Cross-function non-local control flow. (Functions can break and continue out of outer loops even if the function wasnt defined in it.)
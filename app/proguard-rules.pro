# App-specific R8 rules. Library consumer rules cover Compose and DataStore.

# Recipe files store these enum names. Keep them stable in minified builds.
-keep enum com.rrp.pizzadough.calculator.YeastType { *; }
-keep enum com.rrp.pizzadough.calculator.PrefermentType { *; }

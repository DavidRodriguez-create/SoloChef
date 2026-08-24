# Recipe and ingredient POJOs are only ever instantiated reflectively by Gson, so
# R8 sees no constructor call and would otherwise strip them and rename their fields
# (field names are the JSON keys).
-keep class com.solochef.app.data.model.** { *; }

package com.pamn.evolve.data.local.converter

import androidx.room.TypeConverter
import com.pamn.evolve.data.model.Category
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Type
import com.pamn.evolve.data.model.StatKey
import org.json.JSONArray

class DatabaseConverters {
    @TypeConverter fun typeToString(value: Type): String = value.name
    @TypeConverter fun stringToType(value: String): Type = Type.valueOf(value)
    @TypeConverter fun categoryToString(value: Category): String = value.name
    @TypeConverter fun stringToCategory(value: String): Category = Category.valueOf(value)
    @TypeConverter fun genderToString(value: Gender): String = value.name
    @TypeConverter fun stringToGender(value: String): Gender = Gender.valueOf(value)
    @TypeConverter fun statToString(value: StatKey?): String? = value?.name
    @TypeConverter fun stringToStat(value: String?): StatKey? = value?.let(StatKey::valueOf)
    @TypeConverter fun stringsToJson(value: List<String>): String = JSONArray(value).toString()
    @TypeConverter fun jsonToStrings(value: String): List<String> {
        val array = JSONArray(value)
        return (0 until array.length()).map(array::getString)
    }
    @TypeConverter fun gendersToJson(value: List<Gender>): String = JSONArray(value.map(Gender::name)).toString()
    @TypeConverter fun jsonToGenders(value: String): List<Gender> {
        val array = JSONArray(value)
        return (0 until array.length()).map { Gender.valueOf(array.getString(it)) }
    }
}

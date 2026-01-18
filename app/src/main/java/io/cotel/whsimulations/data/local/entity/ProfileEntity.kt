package io.cotel.whsimulations.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "profiles")
data class ProfileEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  val name: String,
  val toughness: Int,
  val armorSave: Int,
  val invulnerableSave: Int?,
  val woundsPerModel: Int,
  val feelNoPain: Int?,
)

data class ProfileWithWeapons(
  @Embedded val profile: ProfileEntity,
  @Relation(
    parentColumn = "id",
    entityColumn = "profileId",
  )
  val weapons: List<WeaponEntity>,
)

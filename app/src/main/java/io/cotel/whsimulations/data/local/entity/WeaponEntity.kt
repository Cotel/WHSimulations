package io.cotel.whsimulations.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "weapons",
  foreignKeys = [
    ForeignKey(
      entity = ProfileEntity::class,
      parentColumns = ["id"],
      childColumns = ["profileId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index("profileId")],
)
data class WeaponEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0L,
  val profileId: Long,
  val type: WeaponType,
  val name: String,
  val attacks: String,
  val skill: Int,
  val strength: Int,
  val armorPenetration: Int,
  val damage: String,
  val range: Int?,
) {
  enum class WeaponType {
    MELEE,
    RANGED,
  }
}

package com.repairmemory.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RepairDao {
    @Query("SELECT * FROM Repair ORDER BY id DESC") fun repairs(): Flow<List<Repair>>
    @Transaction
    @Query("SELECT * FROM Step WHERE repairId = :repairId ORDER BY position, id")
    fun steps(repairId: Long): Flow<List<StepWithPhotos>>
    @Query("SELECT file FROM Photo WHERE stepId IN (SELECT id FROM Step WHERE repairId = :repairId)")
    suspend fun filesForRepair(repairId: Long): List<String>
    @Query("SELECT audio FROM Step WHERE repairId = :repairId AND audio != ''")
    suspend fun audioForRepair(repairId: Long): List<String>
    @Query("UPDATE Step SET audio = :audio WHERE id = :stepId") suspend fun setAudio(stepId: Long, audio: String)
    @Update suspend fun update(photo: Photo)
    @Query("""SELECT * FROM Repair WHERE instr(lower(name || ' ' || maker || ' ' || model || ' ' || serial || ' ' || category || ' ' || initialCondition || ' ' || finalCondition), lower(:text)) > 0
        OR id IN (SELECT repairId FROM Step WHERE instr(lower(note || ' ' || label), lower(:text)) > 0)
        OR id IN (SELECT repairId FROM Item WHERE instr(lower(name || ' ' || details || ' ' || notes), lower(:text)) > 0)
        OR id IN (SELECT repairId FROM LogEntry WHERE instr(lower(category || ' ' || expected || ' ' || actual || ' ' || unit || ' ' || title || ' ' || details || ' ' || component || ' ' || location), lower(:text)) > 0)
        ORDER BY id DESC""")
    fun search(text: String): Flow<List<Repair>>
    @Query("SELECT * FROM Item WHERE repairId = :repairId ORDER BY tool, id")
    fun items(repairId: Long): Flow<List<Item>>
    @Query("UPDATE Item SET stepId = 0 WHERE stepId = :stepId") suspend fun unlinkItems(stepId: Long)
    @Query("UPDATE Item SET photo = :file WHERE id = :id") suspend fun setItemPhoto(id: Long, file: String)
    @Query("SELECT * FROM LogEntry WHERE repairId = :repairId ORDER BY time, id")
    fun entries(repairId: Long): Flow<List<LogEntry>>
    @Insert suspend fun insert(entry: LogEntry): Long
    @Update suspend fun update(entry: LogEntry)
    @Delete suspend fun delete(entry: LogEntry)
    @Query("UPDATE LogEntry SET linkId = 0 WHERE linkId = :id") suspend fun unlinkEntries(id: Long)
    @Query("SELECT * FROM LogEntry ORDER BY time DESC") fun history(): Flow<List<LogEntry>>
    @Query("SELECT StepDocument.* FROM StepDocument JOIN Step ON Step.id = stepId WHERE repairId = :repairId")
    fun links(repairId: Long): Flow<List<StepDocument>>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun link(link: StepDocument)
    @Delete suspend fun unlink(link: StepDocument)
    @Insert suspend fun insert(item: Item)
    @Update suspend fun update(item: Item)
    @Delete suspend fun delete(item: Item)
    @Query("SELECT rebuild FROM Step WHERE repairId = :repairId AND rebuild != ''")
    suspend fun rebuildForRepair(repairId: Long): List<String>
    @Query("UPDATE Step SET rebuild = :file WHERE id = :stepId") suspend fun setRebuild(stepId: Long, file: String)
    @Query("SELECT rebuild FROM Step WHERE id = :stepId") suspend fun rebuildOf(stepId: Long): String?
    @Query("SELECT COUNT(*) FROM Repair WHERE status = 'In progress'") suspend fun unfinishedCount(): Int
    @Insert suspend fun insert(repair: Repair): Long
    @Query("SELECT COALESCE(MAX(position), 0) + 1 FROM Step WHERE repairId = :repairId")
    suspend fun nextPosition(repairId: Long): Int
    @Transaction suspend fun swap(a: Step, b: Step) {
        update(a.copy(position = b.position))
        update(b.copy(position = a.position))
    }
    @Insert suspend fun insert(step: Step): Long
    @Insert suspend fun insert(photo: Photo)
    @Update suspend fun update(repair: Repair)
    @Update suspend fun update(step: Step)
    @Delete suspend fun delete(repair: Repair)
    @Delete suspend fun delete(step: Step)
    @Query("UPDATE Step SET done = 0, skipped = 0 WHERE repairId = :repairId") suspend fun resetDone(repairId: Long)
}

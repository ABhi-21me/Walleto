package com.walleto.app.data.repository

import com.walleto.app.data.local.dao.GoalDao
import com.walleto.app.data.local.dao.TransactionDao
import com.walleto.app.data.local.dao.UserDao
import com.walleto.app.data.local.entity.SavingsGoal
import com.walleto.app.data.local.entity.TransactionEntity
import com.walleto.app.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow

class WalletoRepository(
    private val transactionDao: TransactionDao,
    private val userDao: UserDao,
    private val goalDao: GoalDao
) {
    fun getAllTransactions(): Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    suspend fun insertTransaction(tx: TransactionEntity) = transactionDao.insertTransaction(tx)
    
    fun getUserProfile(): Flow<UserProfile?> = userDao.getUserProfile()
    suspend fun updateProfile(profile: UserProfile) = userDao.insertOrUpdateProfile(profile)
    
    fun getAllGoals(): Flow<List<SavingsGoal>> = goalDao.getAllGoals()
    suspend fun insertGoal(goal: SavingsGoal) = goalDao.insertGoal(goal)
}


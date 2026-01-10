package com.wonderfood.kitablastversion.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

/**
 * Helper class for Firebase Authentication operations
 * Provides easy-to-use methods for user authentication
 */
object AuthHelper {
    private val auth = FirebaseAuth.getInstance()
    
    /**
     * Get currently logged in user
     * @return FirebaseUser if logged in, null otherwise
     */
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }
    
    /**
     * Check if user is logged in
     * @return true if user is authenticated, false otherwise
     */
    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }
    
    /**
     * Sign up with email and password
     * @param email User's email
     * @param password User's password
     * @param displayName Optional display name
     * @return Pair of FirebaseUser and error message (user is null if failed)
     */
    suspend fun signUpWithEmail(email: String, password: String, displayName: String? = null): Pair<FirebaseUser?, String?> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user
            
            // Update display name if provided
            if (user != null && !displayName.isNullOrEmpty()) {
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(displayName)
                    .build()
                user.updateProfile(profileUpdates).await()
            }
            
            Pair(user, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(null, e.localizedMessage ?: "Sign up failed")
        }
    }
    
    /**
     * Sign in with email and password
     * @param email User's email
     * @param password User's password
     * @return Pair of FirebaseUser and error message (user is null if failed)
     */
    suspend fun signInWithEmail(email: String, password: String): Pair<FirebaseUser?, String?> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Pair(result.user, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(null, e.localizedMessage ?: "Sign in failed")
        }
    }
    
    /**
     * Sign out current user
     */
    fun signOut() {
        auth.signOut()
    }
    
    /**
     * Send password reset email
     * @param email User's email
     * @return Pair of success status and error message (error is null if successful)
     */
    suspend fun sendPasswordResetEmail(email: String): Pair<Boolean, String?> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Pair(true, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(false, e.localizedMessage ?: "Failed to send password reset email")
        }
    }
    
    /**
     * Update user profile
     * @param displayName New display name
     * @param photoUrl New photo URL (optional)
     * @return Pair of success status and error message (error is null if successful)
     */
    suspend fun updateUserProfile(displayName: String? = null, photoUrl: String? = null): Pair<Boolean, String?> {
        return try {
            val user = auth.currentUser ?: return Pair(false, "No user logged in")
            val profileUpdates = UserProfileChangeRequest.Builder().apply {
                if (displayName != null) setDisplayName(displayName)
                if (photoUrl != null) setPhotoUri(android.net.Uri.parse(photoUrl))
            }.build()
            
            user.updateProfile(profileUpdates).await()
            Pair(true, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(false, e.localizedMessage ?: "Failed to update profile")
        }
    }
    
    /**
     * Update user email
     * @param newEmail New email address
     * @return Pair of success status and error message (error is null if successful)
     */
    suspend fun updateEmail(newEmail: String): Pair<Boolean, String?> {
        return try {
            val user = auth.currentUser ?: return Pair(false, "No user logged in")
            user.updateEmail(newEmail).await()
            Pair(true, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(false, e.localizedMessage ?: "Failed to update email")
        }
    }
    
    /**
     * Update user password
     * @param newPassword New password
     * @return Pair of success status and error message (error is null if successful)
     */
    suspend fun updatePassword(newPassword: String): Pair<Boolean, String?> {
        return try {
            val user = auth.currentUser ?: return Pair(false, "No user logged in")
            user.updatePassword(newPassword).await()
            Pair(true, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(false, e.localizedMessage ?: "Failed to update password")
        }
    }
    
    /**
     * Delete current user account
     * @return Pair of success status and error message (error is null if successful)
     */
    suspend fun deleteAccount(): Pair<Boolean, String?> {
        return try {
            val user = auth.currentUser ?: return Pair(false, "No user logged in")
            user.delete().await()
            Pair(true, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(false, e.localizedMessage ?: "Failed to delete account")
        }
    }
    
    /**
     * Send email verification
     * @return Pair of success status and error message (error is null if successful)
     */
    suspend fun sendEmailVerification(): Pair<Boolean, String?> {
        return try {
            val user = auth.currentUser ?: return Pair(false, "No user logged in")
            user.sendEmailVerification().await()
            Pair(true, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(false, e.localizedMessage ?: "Failed to send verification email")
        }
    }
    
    /**
     * Check if current user's email is verified
     * @return true if verified, false otherwise
     */
    fun isEmailVerified(): Boolean {
        return auth.currentUser?.isEmailVerified ?: false
    }
    
    /**
     * Get user ID
     * @return User ID if logged in, null otherwise
     */
    fun getUserId(): String? {
        return auth.currentUser?.uid
    }
    
    /**
     * Get user email
     * @return User email if logged in, null otherwise
     */
    fun getUserEmail(): String? {
        return auth.currentUser?.email
    }
    
    /**
     * Get user display name
     * @return User display name if set, null otherwise
     */
    fun getUserDisplayName(): String? {
        return auth.currentUser?.displayName
    }
}

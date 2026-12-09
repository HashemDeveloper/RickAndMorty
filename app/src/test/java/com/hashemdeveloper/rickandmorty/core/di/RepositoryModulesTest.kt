package com.hashemdeveloper.rickandmorty.core.di

import com.hashemdeveloper.rickandmorty.data.repository.SearchCharacterRepositoryImpl
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import dagger.Binds
import dagger.Module
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Modifier
import javax.inject.Singleton

class RepositoryModulesTest {

    @Test
    fun repositoryModule_isAbstractDaggerModule() {
        assertTrue(RepositoryModules::class.java.isAnnotationPresent(Module::class.java))
        assertTrue(Modifier.isAbstract(RepositoryModules::class.java.modifiers))
    }

    @Test
    fun searchRepositoryBinding_bindsSingletonImplementationToInterface() {
        val binding = RepositoryModules::class.java.getDeclaredMethod(
            "bindSearchCharacterRepository",
            SearchCharacterRepositoryImpl::class.java
        )

        assertTrue(Modifier.isAbstract(binding.modifiers))
        assertTrue(binding.isAnnotationPresent(Binds::class.java))
        assertTrue(binding.isAnnotationPresent(Singleton::class.java))
        assertEquals(SearchCharacterRepositoryImpl::class.java, binding.parameterTypes.single())
        assertEquals(SearchCharacterRepository::class.java, binding.returnType)
    }
}

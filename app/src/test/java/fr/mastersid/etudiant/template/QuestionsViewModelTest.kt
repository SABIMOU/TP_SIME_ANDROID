package fr.mastersid.etudiant.template

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import fr.mastersid.etudiant.template.domain.model.Question
import fr.mastersid.etudiant.template.domain.repository.QuestionsRepository
import fr.mastersid.etudiant.template.domain.repository.QuestionsResponse
import fr.mastersid.etudiant.template.presentation.items.QuestionsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuestionsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private class FakeRepository : QuestionsRepository {
        override val questionsResponse = MutableSharedFlow<QuestionsResponse>()
        override suspend fun updateQuestionsInfo() = Unit
    }

    private val repository = FakeRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `le filtre survit a une mise a jour`() = runTest {
        val viewModel = QuestionsViewModel(repository)
        viewModel.toggleFilter(true)
        repository.questionsResponse.emit(
            QuestionsResponse.Idle(listOf(Question(1, "Avec", 2), Question(2, "Sans", 0)))
        )
        assertEquals(listOf(2), viewModel.uiState.value!!.displayedQuestions.map { it.id })
    }

    @Test
    fun `une erreur garde la liste et peut etre fermee`() = runTest {
        val viewModel = QuestionsViewModel(repository)
        repository.questionsResponse.emit(QuestionsResponse.Idle(listOf(Question(1, "Avec", 2))))
        repository.questionsResponse.emit(QuestionsResponse.Error("Erreur réseau"))
        assertEquals("Erreur réseau", viewModel.uiState.value!!.errorMessage)
        assertEquals(1, viewModel.uiState.value!!.questions.size)
        viewModel.dismissError()
        assertNull(viewModel.uiState.value!!.errorMessage)
    }
}

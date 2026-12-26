package fr.mastersid.etudiant.template

import fr.mastersid.etudiant.template.data.local.dao.AppDao
import fr.mastersid.etudiant.template.data.local.entity.QuestionEntity
import fr.mastersid.etudiant.template.data.remote.api.StackOverflowApiService
import fr.mastersid.etudiant.template.data.remote.dto.QuestionDto
import fr.mastersid.etudiant.template.data.remote.dto.QuestionsEnvelopeDto
import fr.mastersid.etudiant.template.data.repository.RemoteQuestionsRepository
import fr.mastersid.etudiant.template.domain.model.Question
import fr.mastersid.etudiant.template.domain.repository.QuestionsResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class RemoteQuestionsRepositoryTest {

    private class FakeDao : AppDao {
        private val table = MutableStateFlow<List<QuestionEntity>>(emptyList())
        override suspend fun insertAll(questions: List<QuestionEntity>) { table.value = questions }
        override fun getQuestionsFlow() = table
    }

    @Test
    fun `les questions telechargees sont nettoyees puis lues dans la base`() = runTest {
        val api = StackOverflowApiService {
            QuestionsEnvelopeDto(listOf(QuestionDto(1, "&quot;val&quot; ?", 0, 5L, "<p>Bonjour</p>")))
        }
        val repository = RemoteQuestionsRepository(api, FakeDao())
        repository.updateQuestionsInfo()
        assertEquals(
            QuestionsResponse.Idle(listOf(Question(1, "\"val\" ?", 0, 5L, "Bonjour"))),
            repository.questionsResponse.first()
        )
    }

    @Test
    fun `une coupure reseau donne une erreur`() = runTest {
        val repository = RemoteQuestionsRepository({ throw IOException() }, FakeDao())
        repository.updateQuestionsInfo()
        assertEquals(QuestionsResponse.Error("Erreur réseau"), repository.questionsResponse.first())
    }
}

package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.local.LearnContent
import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.data.model.LearnCategory

interface LearnRepository {
    fun getAllArticles(): List<LearnArticle>
    fun getArticleById(id: String): LearnArticle?
    fun getArticlesByCategory(category: LearnCategory): List<LearnArticle>
    fun searchArticles(query: String): List<LearnArticle>
}

class LocalLearnRepository(
    private val articles: List<LearnArticle> = LearnContent.articles
) : LearnRepository {
    private val whitespaceRegex = Regex("\\s+")

    override fun getAllArticles(): List<LearnArticle> {
        return articles
    }

    override fun getArticleById(id: String): LearnArticle? {
        return articles.firstOrNull { article ->
            article.id == id
        }
    }

    override fun getArticlesByCategory(category: LearnCategory): List<LearnArticle> {
        return articles.filter { article ->
            article.category == category
        }
    }

    override fun searchArticles(query: String): List<LearnArticle> {
        val keyword = query.trim().replace(whitespaceRegex, " ")

        if (keyword.isEmpty()) {
            return articles
        }

        return articles.filter { article ->
            article.title.contains(
                keyword,
                ignoreCase = true
            ) || article.content
                .replace(whitespaceRegex, " ")
                .contains(
                    keyword,
                    ignoreCase = true
                )
        }
    }

}
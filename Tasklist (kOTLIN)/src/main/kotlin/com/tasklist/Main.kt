package com.tasklist

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.int
import com.tasklist.api.KotlinxJsonMapper
import com.tasklist.api.TaskController
import com.tasklist.core.logger
import com.tasklist.domain.InMemoryTaskRepository
import io.javalin.Javalin

private val log = logger<Application>()

class Application : CliktCommand() {
    override fun help(context: Context) = "Tasklist REST API server"

    private val port by option("--port", help = "Server port").int().default(8080)
    private val host by option("--host", help = "Server host").default("0.0.0.0")

    override fun run() {
        val repo = InMemoryTaskRepository()
        val controller = TaskController(repo)

        val app = Javalin.create { config ->
            config.jsonMapper(KotlinxJsonMapper())
            config.requestLogger.http { ctx, ms ->
                log.info("${ctx.method()} ${ctx.endpoint().path} -> ${ctx.status()} (${ms}ms)")
            }
            config.routes.get("/api/tasks", controller::getAll)
            config.routes.post("/api/tasks", controller::create)
            config.routes.get("/api/tasks/{id}", controller::getById)
            config.routes.put("/api/tasks/{id}", controller::update)
            config.routes.delete("/api/tasks/{id}", controller::delete)
        }

        app.start(host, port)
        log.info("Server started on $host:$port")
    }
}

fun main(args: Array<String>) = Application().main(args)

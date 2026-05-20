<#import "layout.ftlh" as layout>
<@layout.main title="Ошибка">
    <div style="text-align: center; padding: 50px 20px;">
        <h1>⚠️ Ошибка ${statusCode!500}</h1>
        <p style="font-size: 18px; color: #d32f2f;">
            ${errorMessage!'Неизвестная ошибка'}
        </p>
        <p>Время: ${timestamp?string("dd.MM.yyyy HH:mm:ss")}</p>
        <a href="/" class="btn" style="display: inline-block; margin-top: 20px;">Вернуться на главную</a>
    </div>
</@layout.main>
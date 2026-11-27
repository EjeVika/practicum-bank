import org.springframework.cloud.contract.spec.Contract

[
        Contract.make {
            name("Notify about account update")
            description "Уведомление об изменении личной информации пользователя"
            request {
                method POST()
                url '/notify'
                headers {
                    contentType(applicationJson())
                    header 'Authorization', value(
                            // Для консьюмера (WireMock): любой Bearer-токен
                            consumer(regex('Bearer\\s+.+')),
                            // Для провайдера (MockMvc-тест): ровно этот токен
                            producer('Bearer test-token')
                    )
                }
                body '''
                    {
                        "message": "Изменены данные пользователя ivanov: имя - Ivan Ivanov, день рожденья - 1990-01-01",
                        "actionType": "ACCOUNT_INFO_UPDATED"
                   }
                   '''
            }
            response {
                status OK()
                headers {
                    contentType(applicationJson())
                }
                body '''
                    {
                        "message": "Изменены данные пользователя ivanov: имя - Ivan Ivanov, день рожденья - 1990-01-01",
                        "actionType": "ACCOUNT_INFO_UPDATED",
                        "notificationResultMessage": "Уведомление обработано успешно"
                   }
                    '''
            }
        },
        Contract.make {
            name("Notification of unknown type")
            description "Сервис получил уведомление об операции неизвестного типа"
            request {
                method POST()
                url '/notify'
                headers {
                    contentType(applicationJson())
                    header 'Authorization', value(
                            // Для консьюмера (WireMock): любой Bearer-токен
                            consumer(regex('Bearer\\s+.+')),
                            // Для провайдера (MockMvc-тест): ровно этот токен
                            producer('Bearer test-token')
                    )
                }
                body '''
                    {
                        "message": "Пользователь удален из системы",
                        "actionType": "REMOVE_ACCOUNT"
                   }
                   '''
            }
            response {
                status OK()
                headers {
                    contentType(applicationJson())
                }
                body '''
                    {
                        "message": "Пользователь удален из системы",
                        "actionType": "UNKNOWN",
                        "notificationResultMessage": "Уведомление обработано успешно"
                   }
                    '''
            }
        }
]
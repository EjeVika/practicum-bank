import org.springframework.cloud.contract.spec.Contract

[
        Contract.make {
            name("Notify about deposit")
            description "Уведомление о пополнении счета"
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
                        "message": "Внесено 100 рублей на ЛС пользователя ivanov",
                        "actionType": "deposit"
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
                        "message": "Внесено 100 рублей на ЛС пользователя ivanov",
                        "actionType": "DEPOSIT",
                        "notificationResultMessage": "Уведомление обработано успешно"
                   }
                    '''
            }
        }
]
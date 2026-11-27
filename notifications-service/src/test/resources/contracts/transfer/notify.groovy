package contracts.transfer

import org.springframework.cloud.contract.spec.Contract

[
        Contract.make {
            name("Notify about transfer")
            description "Уведомление о переводе средств со счета на счет"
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
                        "message": "Выполнен перевод 100 рублей со счета пользователя ivanov на счет пользователя sidorov",
                        "actionType": "TRANSFER"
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
                        "message": "Выполнен перевод 100 рублей со счета пользователя ivanov на счет пользователя sidorov",
                        "actionType": "TRANSFER",
                        "notificationResultMessage": "Уведомление обработано успешно"
                   }
                    '''
            }
        }
]
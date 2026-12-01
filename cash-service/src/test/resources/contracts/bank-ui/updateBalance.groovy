import org.springframework.cloud.contract.spec.Contract

[
        Contract.make {
            name("Deposit cash to account")
            description "Положить деньги на счет"
            request {
                method POST()
                url $(consumer('/api/v1/cash/ivanov'), producer('/cash/ivanov'))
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
                        "sum": "100.5",
                        "action": "PUT"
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
                        "login":"ivanov",
                        "resultBalance":200.5,
                        "sum":100.5,
                        "action":"PUT",
                        "message":"На счет успешно положено 100.5 рублей"
                    }
                    '''
            }
        },
        Contract.make {
            name("Withdraw cash from account success")
            description "Успешно снять деньги со счета"
            request {
                method POST()
                url $(consumer('/api/v1/cash/sidorov'), producer('/cash/sidorov'))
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
                        "sum": "100.5",
                        "action": "GET"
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
                        "login":"sidorov",
                        "resultBalance":200,
                        "sum":100.5,
                        "action":"GET",
                        "message":"На счет успешно положено 100.5 рублей"
                    }
                    '''
            }
        }
]
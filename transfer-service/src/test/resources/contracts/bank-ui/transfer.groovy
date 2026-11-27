import org.springframework.cloud.contract.spec.Contract

Contract.make {
    name("Transfer")
    description "Перевести деньги с одного счета на другой"
    request {
        method POST()
        url $(consumer('/api/v1/transfer'), producer('/transfer'))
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
                "toAccountLogin": "sidorov",
                "fromAccountLogin": "ivanov"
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
                "sum":100.5,
                "toAccountLogin":"sidorov",
                "fromAccountLogin":"ivanov",
                "fromAccountBalance":100,
                "message":"Переведено 100.5 рублей на счет sidorov"
            }
            '''
    }
}

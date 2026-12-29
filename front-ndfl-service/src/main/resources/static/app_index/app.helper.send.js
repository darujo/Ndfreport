angular.module('ndflService').controller('appSendController', function ($http, $location) {
    $location.sendPost = function (patch, param, body, result, load, check404, parsError) {
        console.log("SendPost");
        if (load) {
            load = true;

            $http.post(patch, body,
                {
                    // url: constPatchUpdate,
                    // method: "post",
                    params: param,
                    // data: formData,
                    // reportProgress: true, // Без observe: 'events' не работает
                    // observe: 'events', // без reportProgress: true только HttpEventType.Sent и HttpEventType.Response
                    // transformRequest: angular.identity,
                    // блокирует преобразование ответа в объект, а мы этого не хотим,
                    // но так все равно пытается распарсить его как json хотя в ответе text
                    // transformResponse: angular.identity,
                    // headers: {
                    //     'Content-Type': undefined
                    // },
                    // uploadEventHandlers: {
                    //     progress: function (event) {
                    //         if (event.lengthComputable) {
                    //             console.log(event);
                    //             let progressPercentage = Math.round((event.loaded / event.total) * 100);
                    //             $scope.uploadProgress = progressPercentage;
                    //             console.log('Upload Progress: ' + progressPercentage + '%');
                    //         }
                    //     }
                    // }

                    // , formData, config
                }
            ).then(function (response) {
                console.log("SendPostOk")
                console.log(response);
                load = false;
                result(response)
                // alert("Обновление успешно отправлено");
            }, function errorCallback(response) {
                load = false;
                console.log("----error---");
                console.log(response);

                $location.checkAuthorized(response, check404)
                if (parsError !== null) {
                    parsError(response)
                }
            });
        } else {
            alert("Подождите отправляется предыдущее обновление")
        }

    }

    $location.sendFile = function (patch, param, body, result, load, getPercentStatus, check404, parsError) {
        console.log("SendFile",load);
        if (!load) {
            load = true;

            $http.post(patch, body,
                {
                    // url: constPatchUpdate,
                    // method: "post",
                    params: param,
                    // data: formData,
                    // reportProgress: true, // Без observe: 'events' не работает
                    // observe: 'events', // без reportProgress: true только HttpEventType.Sent и HttpEventType.Response
                    transformRequest: angular.identity,
                    // блокирует преобразование ответа в объект, а мы этого не хотим
                    // transformResponse: angular.identity,
                    headers: {
                        'Content-Type': undefined
                    },
                    uploadEventHandlers: {
                        progress: function (event) {
                            if (event.lengthComputable && getPercentStatus != null) {
                                console.log(event);
                                let progressPercentage = Math.round((event.loaded / event.total) * 100);
                                getPercentStatus(progressPercentage);
                                console.log('Upload Progress: ' + progressPercentage + '%');
                            }
                        }
                    }

                    // , formData, config
                }
            )
                .then(function (response) {
                    console.log("Send Update")
                    console.log(response);
                    load = false;
                    result(response.data)
                    alert("Файлы загружены оплатите заказа и после получите отчет");

                }, function errorCallback(response) {
                    load = false;
                    console.log(response);

                    console.log(response.data.message)
                    $location.checkAuthorized(response, check404);
                    if (parsError !== null) {
                        parsError(response)
                    }
                });
        } else {
            alert("Подождите отправляется предыдущее обновление")
        }

    }

    $location.sendGet = function (patch, param, result, load, check404) {
        if (load) {
            alert("Подождите обрабатывается предыдущий запрос")
        } else {
            console.log(param);
            $http({
                url: patch,
                method: "get",
                params: param


            }).then(function (response) {
                console.log("response :");
                console.log(response);
                console.log("response,data :");
                console.log(response.data);
                load = false;
                result(response.data);

            }, function errorCallback(response) {
                load = false;
                console.log(response)
                if ($location.checkAuthorized(response, check404)) {
                    //     alert(response.data.message);
                }

            });
        }
    }
});
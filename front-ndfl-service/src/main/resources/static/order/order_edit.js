angular.module('ndflService').controller('orderEditController', function ($scope, $http, $location) {
        const constPatchOrder = window.location.origin + '/order-service/order';
        $scope.FormFile = {
            // desc: "",
            files: [],
            delimDouble: "."
            // ,
            // dateUpdate: new Date(),
            // type: "null"
        }
        $scope.InfoTypes = null;
        $scope.Message = {};
        $scope.sendMessageForAll = false;
        // $scope.onFileSelected = function(event) {
        //     console.log(event)
        //     this.fileToUpload = event.item(0);
        // }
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

                    $location.checkAuthorized(response,check404)
                    if (parsError !== null){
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
                    $scope.load = false;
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
        let parsOrder = function (result) {
            $scope.Order = result;
        }
        let getOrder = function (id) {
            console.log("getOrder");
            console.log("запрос данных проектов");
            $location.sendGet(constPatchOrder + "/" + id, null, parsOrder, $scope.load, true)

        }
        let parsStatus = function (response) {
            $scope.StatusList = response;
        }
        $location.sendGet(constPatchOrder + "/status", null, parsStatus, null, true);

        $scope.Filt = {}
        $location.parserFilter($scope.Filt);
        let orderId = $scope.Filt.orderId;
        getOrder(orderId);
        $scope.backOrder = function () {
            $location.path('/order');

        }
        console.log("Start");
        $scope.back = function () {
            $location.openPath('/order')
        }

    }
)
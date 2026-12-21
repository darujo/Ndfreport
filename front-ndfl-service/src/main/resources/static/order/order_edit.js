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
        let parsStatus = function (response){
            $scope.OrderList = response;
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
    }
)
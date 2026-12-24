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
);
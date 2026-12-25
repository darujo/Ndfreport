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

        $scope.Order = {
            id: null,
            delimDouble: ".",
            status: null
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
        let resultOk = function () {
            alert("Файлы загружены оплатите заказа и после получите отчет");
            $scope.backOrder()
        }
        let processStatus = function (progressPercentage) {
            $scope.uploadProgress = progressPercentage;
        }
        $scope.sendMessage = function () {
            const formData = new FormData();
            // formData.append('file', $scope.uploadedFile);
            // console.log($scope.uploadedFile)
            console.log(formData);
            // formData.append("description", $scope.FormFile.desc);
            for (let i = 0; i < $scope.FormFile.files.length; i++) {
                formData.append("file", $scope.FormFile.files[i]);
            }
            formData.put("order", $scope.Order);
            // formData.append("delimDouble",$scope.FormFile.delimDouble)
            console.log("SendMessage");
            $location.sendFile(
                constPatchOrder,
                {delimDouble: $scope.FormFile.delimDouble},
                formData,
                resultOk,
                $scope.sendMessageForAll,
                processStatus,
                true,
                null)

        }


    }
);
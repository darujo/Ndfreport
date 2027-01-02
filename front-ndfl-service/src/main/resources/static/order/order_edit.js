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
        $scope.statusOption = function (status) {
            // console.log(release)
            // console.log(typeof release !== "undefined" && release.issuingReleaseFact !== "undefined" && release.issuingReleaseFact !== null)
            if (typeof status !== "undefined" && typeof status.view !== "undefined" && !status.view) {
                return "disabled";
            }
            return false;
        }
        $scope.Order = {
            id: null,
            delimDouble: ".",
            status: null
        }
        $scope.InfoTypes = null;
        $scope.Message = {};
        $scope.sendMessageForAll = false;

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
            $location.openPath('/order_status',{"orderId" : orderId});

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
        $scope.sendOrder = function () {
            console.log("sendOrder")
            const formData = new FormData();
            // formData.append('file', $scope.uploadedFile);
            // console.log($scope.uploadedFile)
            console.log(formData);
            // formData.append("description", $scope.FormFile.desc);
            for (let i = 0; i < $scope.FormFile.files.length; i++) {
                formData.append("file", $scope.FormFile.files[i]);
            }
            // formData.append("order", $scope.Order);
            // formData.append("delimDouble",$scope.FormFile.delimDouble)
            console.log("SendMessage");
            $location.sendFile(
                constPatchOrder,
                // null,
                {order: $scope.Order},
                formData,
                resultOk,
                $scope.sendMessageForAll,
                processStatus,
                true,
                null)

        }


    }
);
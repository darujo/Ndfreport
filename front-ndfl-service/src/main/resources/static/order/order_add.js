// let updateApp = ;
//
// // DIRECTIVE - FILE MODEL
// updateApp.directive('fileModel', ['$parse', function ($parse) {
//     return {
//         restrict: 'A',
//         link: function (scope, element, attrs) {
//             let model = $parse(attrs.fileModel);
//             let modelSetter = model.assign;
//             console.log(element[0])
//             element.bind('change', function () {
//                 scope.$apply(function () {
//                     modelSetter(scope, element[0].files);
//                 });
//             });
//         }
//     };
// }]);

angular.module('ndflService').controller('orderAddController', function ($scope, $http, $location) {
        const constPatchOrder = window.location.origin + '/order-service/order';
        $scope.FormFile = {
            // desc: "",
            files: [],
            delimDouble: "."

        }

        $scope.sendMessageForAll = false;

        let resultOk = function (result) {
            // alert("Файлы загружены оплатите заказа и после получите отчет");
            $scope.backOrder(result.id)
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

        console.log("$scope.FormFile.type", $scope.FormFile.type, $scope.FormFile.type === "null");
        $scope.backOrder = function (id) {
            $location.openPath('/order_status',{"orderId" : id});

        }
        console.log("Start");

        // $scope.loadInfoType();
        $scope.getProcess = function () {
            return {width: $scope.uploadProgress + "%"}
        }
    }
)